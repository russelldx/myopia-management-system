package com.swpu.myopia_management.util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * TimeUtil
 * 时间工具类
 * @author russell
 * @date 2026/1/29
 */
public class TimeUtil {
    /**
     * 计算当前时间到月底的时间差（以秒为单位）
     */
    public static int timeToEndMonth(LocalDate now) {
        return timeToSpecifiedDayEnd(getLastDayOfMonth(now));
    }
    /**
     * 计算当前时间到当天结束的时间差（以秒为单位）
     */
    public static int timeToMidnight() {
        return timeToSpecifiedDayEnd(LocalDate.now());
    }

    /**
     * 计算当前时间到指定天结束的时间差（以秒为单位）
     */
    public static int timeToSpecifiedDayEnd(LocalDate specifiedDay) {
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(now, getEndOfDay(specifiedDay));
        return (int) duration.getSeconds();
    }

    /**
     * 获取指定日期的结束时间
     * @param date 指定日期
     * @return 当天结束时间 (23:59:59)
     */
    public static LocalDateTime getEndOfDay(LocalDate date) {
        return date.atTime(23, 59, 59);
    }

    /**
     * 计算当前时间到指定时间(如2026-2-28 08:00)的时间差（分）
     * @param localDate 日期
     * @param specifiedTime 指定时间字符串，格式为 "HH:mm"
     * @return 时间差（分）
     */
    public static int timeToSpecifiedTime(LocalDate localDate, String specifiedTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime targetTime = localDate.atTime(LocalTime.parse(specifiedTime));
        Duration duration = Duration.between(now, targetTime);
        return (int) duration.toMinutes();
    }

    /**
     * 获取指定天的该月最后一天
     */
    public static LocalDate getLastDayOfMonth(LocalDate date) {
        return date.withDayOfMonth(date.lengthOfMonth());
    }

    /**
     * 获取指定天的该月第一天
     */
    public static LocalDate getFirstDayOfMonth(LocalDate date) {
        return date.withDayOfMonth(1);
    }


    /**
     * 判断规则是否为指定日期格式（绝对日期）
     * 指定日期格式：YYYY年M月D日、YYYY-MM-DD、M月D日、M/D、M-D
     * @param rule 规则字符串
     * @return 是否为指定日期格式
     */
    public static boolean isAbsoluteDateRule(String rule) {
        if (rule == null || rule.isEmpty()) {
            return false;
        }
        String cleanedRule = rule.replaceAll("\\s+", "");
        return !extractAbsoluteDates(cleanedRule, LocalDate.now()).isEmpty();
    }

    /**
     * 解析规则字符串，生成所有复查日期（前6次）
     * 支持格式：
     * - 第X天、第X周、第X个月（如：第一天、一周、一个月）
     * - 每X-Y个月、每X个月（如：每2-3个月、每1个月）
     * - 组合形式：第一天、一周、一个月、后续每2-3个月
     * - 指定日期：4月21日、2026年4月21日、4/21、04-21
     */
    public static List<LocalDate> parseRuleString(String rule, LocalDate baseDate) {
        List<LocalDate> reviewDates = new ArrayList<>();
        if (rule == null || rule.isEmpty()) {
            return reviewDates;
        }

        // 清理字符串：移除空格
        String cleanedRule = rule.replaceAll("\\s+", "");
        String normalizedRule = normalizeRule(cleanedRule);

        // 0. 解析指定日期（如：4月21日、2026年4月21日）
        List<LocalDate> absoluteDates = extractAbsoluteDates(cleanedRule, baseDate);
        
        // 如果解析到指定日期，直接返回（优先级最高）
        if (!absoluteDates.isEmpty()) {
            return absoluteDates.stream()
                    .distinct()
                    .sorted()
                    .limit(6)
                    .toList();
        }

        // 1. 解析所有明确的时间点（第X天/周/月）
        List<TimePoint> timePoints = extractTimePoints(normalizedRule);

        // 2. 解析周期信息（用于后续推算）
        CycleInfo cycleInfo = extractCycleInfo(normalizedRule);

        // 3. 生成复查日期
        if (!timePoints.isEmpty()) {
            // 按时间点生成前几次复查
            for (TimePoint tp : timePoints) {
                reviewDates.add(tp.toDate(baseDate));
            }

            // 如果有后续周期，继续生成直到满6次
            if (cycleInfo != null && hasFollowUpKeyword(normalizedRule)) {
                LocalDate lastDate = reviewDates.get(reviewDates.size() - 1);
                double cycleDays = cycleInfo.getCycleDays();
                while (reviewDates.size() < 6) {
                    lastDate = lastDate.plusDays((long) cycleDays);
                    reviewDates.add(lastDate);
                }
            }
        } else if (cycleInfo != null) {
            // 只有周期信息，按周期生成
            addCycleDates(reviewDates, cycleInfo.getCycleDays(), baseDate);
        }

        // 去重并排序
        return reviewDates.stream()
                .distinct()
                .sorted()
                .limit(6)
                .toList();
    }
    
    /**
     * 辅助方法：按固定周期生成复查日期
     * @param cycleDays 周期（单位：天）
     */
    private static void addCycleDates(List<LocalDate> dates, double cycleDays, LocalDate baseDate) {
        LocalDate current = baseDate.plusDays((long) cycleDays);
        for (int i = 0; i < 6; i++) {
            dates.add(current);
            current = current.plusDays((long) cycleDays);
        }
    }

    /**
     * 从规则字符串中提取指定日期
     * 支持格式：
     * - X月X日/号（如：4月21日、四月二十一号）
     * - YYYY年X月X日（如：2026年4月21日）
     * - YYYY-MM-DD（如：2028-04-21）
     * - X/X 或 X-X（如：4/21、04-21）
     * @param rule 规则字符串（原始字符串，未规范化）
     * @param baseDate 基准日期（用于推断年份）
     */
    private static List<LocalDate> extractAbsoluteDates(String rule, LocalDate baseDate) {
        List<LocalDate> dates = new ArrayList<>();
        
        // 先将中文数字转换为阿拉伯数字
        String converted = convertChineseNumbers(rule);
        
        // 匹配完整日期：YYYY年M月D日/号
        java.util.regex.Matcher fullDateMatcher = java.util.regex.Pattern.compile(
                "(\\d{4})年(\\d{1,2})月(\\d{1,2})[日号]?"
        ).matcher(converted);
        while (fullDateMatcher.find()) {
            int year = Integer.parseInt(fullDateMatcher.group(1));
            int month = Integer.parseInt(fullDateMatcher.group(2));
            int day = Integer.parseInt(fullDateMatcher.group(3));
            if (isValidDate(year, month, day)) {
                dates.add(LocalDate.of(year, month, day));
            }
        }
        
        // 匹配ISO日期格式：YYYY-MM-DD
        java.util.regex.Matcher isoDateMatcher = java.util.regex.Pattern.compile(
                "(\\d{4})-(\\d{1,2})-(\\d{1,2})"
        ).matcher(converted);
        while (isoDateMatcher.find()) {
            int year = Integer.parseInt(isoDateMatcher.group(1));
            int month = Integer.parseInt(isoDateMatcher.group(2));
            int day = Integer.parseInt(isoDateMatcher.group(3));
            if (isValidDate(year, month, day)) {
                dates.add(LocalDate.of(year, month, day));
            }
        }
        
        // 匹配月日格式：M月D日/号（无年份，排除YYYY年X月X日格式）
        java.util.regex.Matcher monthDayMatcher = java.util.regex.Pattern.compile(
                "(?<!\\d{4}年)(\\d{1,2})月(\\d{1,2})[日号]"
        ).matcher(converted);
        while (monthDayMatcher.find()) {
            int month = Integer.parseInt(monthDayMatcher.group(1));
            int day = Integer.parseInt(monthDayMatcher.group(2));
            // 推断年份：如果该日期已过，则为下一年
            LocalDate date = inferYear(baseDate, month, day);
            if (date != null) {
                dates.add(date);
            }
        }
        
        // 匹配斜杠格式：M/D 或 MM/DD
        java.util.regex.Matcher slashMatcher = java.util.regex.Pattern.compile(
                "(?<!\\d)(\\d{1,2})/(\\d{1,2})(?!\\d)"
        ).matcher(converted);
        while (slashMatcher.find()) {
            int month = Integer.parseInt(slashMatcher.group(1));
            int day = Integer.parseInt(slashMatcher.group(2));
            LocalDate date = inferYear(baseDate, month, day);
            if (date != null) {
                dates.add(date);
            }
        }
        
        // 匹配横杠格式：M-D 或 MM-DD（排除 YYYY-MM-DD 和 范围格式如 2-3个月）
        java.util.regex.Matcher dashMatcher = java.util.regex.Pattern.compile(
                "(?<!\\d{4}-)(\\d{1,2})-(\\d{1,2})(?!个?月|周|天)"
        ).matcher(converted);
        while (dashMatcher.find()) {
            int month = Integer.parseInt(dashMatcher.group(1));
            int day = Integer.parseInt(dashMatcher.group(2));
            // 验证是否是有效的月-日（月份1-12，日期合理）
            if (month >= 1 && month <= 12 && day >= 1 && day <= 31) {
                LocalDate date = inferYear(baseDate, month, day);
                if (date != null) {
                    dates.add(date);
                }
            }
        }
        
        return dates;
    }
    
    /**
     * 根据基准日期推断年份
     * 如果指定的月日已过，则返回下一年的日期
     */
    private static LocalDate inferYear(LocalDate baseDate, int month, int day) {
        if (!isValidDate(baseDate.getYear(), month, day)) {
            return null;
        }
        LocalDate thisYear = LocalDate.of(baseDate.getYear(), month, day);
        // 如果日期已过，则为下一年
        if (thisYear.isBefore(baseDate)) {
            return LocalDate.of(baseDate.getYear() + 1, month, day);
        }
        return thisYear;
    }
    
    /**
     * 验证日期是否有效
     */
    private static boolean isValidDate(int year, int month, int day) {
        try {
            LocalDate.of(year, month, day);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 获取下次复查日期（解析结果中的第一个未过期日期）
     */
    public static LocalDate getNextReviewDate(List<LocalDate> reviewDates) {
        LocalDate today = LocalDate.now();
        for (LocalDate date : reviewDates) {
            if (!date.isBefore(today)) {
                return date;
            }
        }
        // 无复查次数限制，所有日期已过期，按最后一个日期+周期推算
        if (!reviewDates.isEmpty()) {
            LocalDate last = reviewDates.get(reviewDates.size() - 1);
            // 默认按2个月补充
            return last.plusMonths(2);
        }
        // TODO 所有日期已过期，不再复查
        return null;
    }
    
    // 数字汉字到阿拉伯数字的映射
    private static final String[] CN_NUMBERS = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"};
    private static final String[] CN_UNITS = {"", "十", "百", "千"};

    /**
     * 规范化规则字符串，统一格式
     * 将数字汉字转换为阿拉伯数字，统一关键词
     */
    private static String normalizeRule(String rule) {
        String normalized = rule.replaceAll("\\s+", "")
                .replace("首", "第一")
                .replace("初次", "第一")
                .replace("取镜后", "")
                .replace("复查", "")
                .replace("复诊", "");

        // 将数字汉字转换为阿拉伯数字
        normalized = convertChineseNumbers(normalized);

        return normalized;
    }

    /**
     * 将字符串中的中文数字转换为阿拉伯数字
     */
    private static String convertChineseNumbers(String str) {
        // 处理简单中文数字：一、二、三...十
        String result = str;
        for (int i = 0; i < CN_NUMBERS.length; i++) {
            result = result.replace(CN_NUMBERS[i], String.valueOf(i));
        }

        // 处理"两"（表示2）
        result = result.replace("两", "2");

        // 处理"几"（表示不确定，这里用3作为中间值）
        result = result.replace("几", "3");

        return result;
    }
    
    /**
     * 判断是否包含后续周期关键词
     */
    private static boolean hasFollowUpKeyword(String rule) {
        return rule.matches(".*(后续|以后|之后|随后|接着|然后|再).*");
    }
    
    /**
     * 从规则字符串中提取所有时间点
     * 支持格式：
     * - 第X天、X天（如：第一天、1天、3天、三天）
     * - 第X周、X周、X个星期、X礼拜（如：一周、2周、三周）
     * - 第X个月、X个月（如：一个月、第2个月、三个月）
     */
    private static List<TimePoint> extractTimePoints(String rule) {
        List<TimePoint> points = new ArrayList<>();

        // 匹配第X天 或 X天（阿拉伯数字或汉字数字，但不匹配"每X天"）
        java.util.regex.Matcher dayMatcher = java.util.regex.Pattern.compile("(?<!每)第?(\\d+)天").matcher(rule);
        while (dayMatcher.find()) {
            int day = Integer.parseInt(dayMatcher.group(1));
            // 第0天或第1天都视为第1天（当天）
            points.add(new TimePoint(day == 0 ? 1 : day, TimeUnit.DAY));
        }

        // 匹配第X周/星期/礼拜（阿拉伯数字或汉字数字，但不匹配"每X周"）
        java.util.regex.Matcher weekMatcher = java.util.regex.Pattern.compile("(?<!每)第?(\\d+)(周|星期|礼拜)").matcher(rule);
        while (weekMatcher.find()) {
            points.add(new TimePoint(Integer.parseInt(weekMatcher.group(1)), TimeUnit.WEEK));
        }

        // 匹配第X个月（阿拉伯数字或汉字数字，但不匹配"每X个月"、范围"X-Y个月"、指定日期"X月X日"）
        java.util.regex.Matcher monthMatcher = java.util.regex.Pattern.compile(
                "(?<!\\d{4}年)(?<!每)(?<!\\d-)第?(\\d+)个?月(?!\\d+[日号])"
        ).matcher(rule);
        while (monthMatcher.find()) {
            int month = Integer.parseInt(monthMatcher.group(1));
            points.add(new TimePoint(month, TimeUnit.MONTH));
        }

        // 去重并按实际天数排序
        List<TimePoint> uniquePoints = new ArrayList<>();
        for (TimePoint tp : points) {
            boolean exists = false;
            for (TimePoint existing : uniquePoints) {
                if (existing.toDays() == tp.toDays()) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                uniquePoints.add(tp);
            }
        }
        uniquePoints.sort(Comparator.comparingLong(TimePoint::toDays));

        return uniquePoints;
    }
    
    /**
     * 判断该月份匹配是否是周期范围的一部分
     */
    private static boolean isPartOfCycleRange(String rule, int position) {
        // 检查前面是否有"每"字或数字范围
        String before = rule.substring(Math.max(0, position - 5), position);
        return before.matches(".*每\\d+[-~到至].*") || before.endsWith("每");
    }
    
    /**
     * 从规则字符串中提取周期信息
     * 支持格式：
     * - 每X个月、每X-Y个月（如：每2个月、2-3个月）
     * - 每X周、每X-Y周（如：每2周、2-3周）
     * - 每X天、每X-Y天（如：每7天、14-21天）
     */
    private static CycleInfo extractCycleInfo(String rule) {
        // 匹配范围周期：每X-Y个月 或 X-Y个月
        java.util.regex.Matcher monthRangeMatcher = java.util.regex.Pattern.compile("每?(\\d+)[-~到至](\\d+)个?月").matcher(rule);
        if (monthRangeMatcher.find()) {
            int min = Integer.parseInt(monthRangeMatcher.group(1));
            int max = Integer.parseInt(monthRangeMatcher.group(2));
            return new CycleInfo((min + max) / 2.0 * 30); // 转换为天数
        }

        // 匹配单一周期：每X个月
        java.util.regex.Matcher monthSingleMatcher = java.util.regex.Pattern.compile("每(\\d+)个?月").matcher(rule);
        if (monthSingleMatcher.find()) {
            int month = Integer.parseInt(monthSingleMatcher.group(1));
            return new CycleInfo(month * 30.0);
        }
        
        // 匹配范围周期：每X-Y周
        java.util.regex.Matcher weekRangeMatcher = java.util.regex.Pattern.compile("每?(\\d+)[-~到至](\\d+)周").matcher(rule);
        if (weekRangeMatcher.find()) {
            int min = Integer.parseInt(weekRangeMatcher.group(1));
            int max = Integer.parseInt(weekRangeMatcher.group(2));
            return new CycleInfo((min + max) / 2.0 * 7); // 转换为天数
        }
        
        // 匹配单一周期：每X周
        java.util.regex.Matcher weekSingleMatcher = java.util.regex.Pattern.compile("每(\\d+)周").matcher(rule);
        if (weekSingleMatcher.find()) {
            int week = Integer.parseInt(weekSingleMatcher.group(1));
            return new CycleInfo(week * 7.0);
        }
        
        // 匹配范围周期：每X-Y天
        java.util.regex.Matcher dayRangeMatcher = java.util.regex.Pattern.compile("每?(\\d+)[-~到至](\\d+)天").matcher(rule);
        if (dayRangeMatcher.find()) {
            int min = Integer.parseInt(dayRangeMatcher.group(1));
            int max = Integer.parseInt(dayRangeMatcher.group(2));
            return new CycleInfo((min + max) / 2.0);
        }
        
        // 匹配单一周期：每X天
        java.util.regex.Matcher daySingleMatcher = java.util.regex.Pattern.compile("每(\\d+)天").matcher(rule);
        if (daySingleMatcher.find()) {
            int day = Integer.parseInt(daySingleMatcher.group(1));
            return new CycleInfo(day);
        }

        return null;
    }

    /**
     * 时间点类
     */
    private static class TimePoint {
        private final int value;
        private final TimeUnit unit;

        TimePoint(int value, TimeUnit unit) {
            this.value = value;
            this.unit = unit;
        }

        LocalDate toDate(LocalDate baseDate) {
            return switch (unit) {
                case DAY -> baseDate.plusDays(value);
                case WEEK -> baseDate.plusWeeks(value);
                case MONTH -> baseDate.plusMonths(value);
            };
        }

        long toDays() {
            return switch (unit) {
                case DAY -> value;
                case WEEK -> value * 7L;
                case MONTH -> value * 30L;
            };
        }
    }
    
    /**
     * 时间单位枚举
     */
    private enum TimeUnit {
        DAY, WEEK, MONTH
    }
    
    /**
     * 周期信息类（存储天数）
     */
    private static class CycleInfo {
        private final double cycleDays;
    
        CycleInfo(double cycleDays) {
            this.cycleDays = cycleDays;
        }
    
        double getCycleDays() {
            return cycleDays;
        }
    }
}
