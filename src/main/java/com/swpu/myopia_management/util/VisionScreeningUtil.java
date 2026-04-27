package com.swpu.myopia_management.util;

import java.math.BigDecimal;

/**
 * 视力筛查工具类
 * 根据视力筛查标准进行近视筛查和预警等级划分
 */
public class VisionScreeningUtil {

    /**
     * 视力正常标准：裸眼视力 >= 5.0
     */
    private static final BigDecimal NORMAL_VISION_THRESHOLD = new BigDecimal("5.0");

    /**
     * 等效球镜度数阈值：-0.50D
     */
    private static final BigDecimal SPHERICAL_EQUIVALENT_THRESHOLD = new BigDecimal("-0.50");

    /**
     * 一级预警视力值：4.9
     */
    private static final BigDecimal LEVEL_ONE_VISION = new BigDecimal("4.9");

    /**
     * 二级预警视力上限：4.8
     */
    private static final BigDecimal LEVEL_TWO_VISION_MAX = new BigDecimal("4.8");

    /**
     * 二级预警视力下限：4.5
     */
    private static final BigDecimal LEVEL_TWO_VISION_MIN = new BigDecimal("4.5");

    /**
     * 三级预警视力值：<= 4.5
     */
    private static final BigDecimal LEVEL_THREE_VISION = new BigDecimal("4.5");

    /**
     * 计算等效球镜度数（Spherical Equivalent, SE）
     * 公式：SE = 球镜度数 + 1/2 × 柱镜度数
     * 
     * @param sphere 球镜度数
     * @param cylinder 柱镜度数
     * @return 等效球镜度数
     */
    public static BigDecimal calculateSphericalEquivalent(BigDecimal sphere, BigDecimal cylinder) {
        if (sphere == null || cylinder == null) {
            return null;
        }
        // SE = Sphere + (Cylinder / 2)
        return sphere.add(cylinder.divide(new BigDecimal("2"), 2, BigDecimal.ROUND_HALF_UP));
    }

    /**
     * 判断是否为筛查性近视
     * 标准：裸眼视力 < 5.0 且 等效球镜度数 < -0.50D
     * 
     * @param bareVision 裸眼视力
     * @param sphere 球镜度数
     * @param cylinder 柱镜度数
     * @return true-筛查性近视，false-非筛查性近视
     */
    public static boolean isMyopiaScreening(BigDecimal bareVision, BigDecimal sphere, BigDecimal cylinder) {
        if (bareVision == null || sphere == null || cylinder == null) {
            return false;
        }
        
        // 裸眼视力 < 5.0
        boolean lowVision = bareVision.compareTo(NORMAL_VISION_THRESHOLD) < 0;
        
        // 计算等效球镜度数
        BigDecimal sphericalEquivalent = calculateSphericalEquivalent(sphere, cylinder);
        
        // 等效球镜度数 < -0.50D
        boolean myopiaRefraction = sphericalEquivalent != null && 
                                   sphericalEquivalent.compareTo(SPHERICAL_EQUIVALENT_THRESHOLD) < 0;
        
        // 同时满足两个条件
        return lowVision && myopiaRefraction;
    }

    /**
     * 获取视力预警风险等级
     * 标准：
     * - 视力 >= 5.0：视力正常
     * - 视力 = 4.9：一级预警
     * - 4.5 < 视力 <= 4.8：二级预警
     * - 视力 <= 4.5：三级预警
     * 
     * @param bareVision 裸眼视力
     * @return 预警风险等级描述
     */
    public static String getWarningRiskLevel(BigDecimal bareVision) {
        if (bareVision == null) {
            return "未知";
        }

        // 视力正常：>= 5.0
        if (bareVision.compareTo(NORMAL_VISION_THRESHOLD) >= 0) {
            return "视力正常";
        }

        // 一级预警：= 4.9
        if (bareVision.compareTo(LEVEL_ONE_VISION) == 0) {
            return "一级预警";
        }

        // 三级预警：<= 4.5
        if (bareVision.compareTo(LEVEL_THREE_VISION) <= 0) {
            return "三级预警";
        }

        // 二级预警：4.5 < 视力 <= 4.8
        if (bareVision.compareTo(LEVEL_TWO_VISION_MIN) > 0 && 
            bareVision.compareTo(LEVEL_TWO_VISION_MAX) <= 0) {
            return "二级预警";
        }

        // 其他情况（理论上不会到这里，但为了代码健壮性保留）
        return "视力异常";
    }

    /**
     * 获取详细的视力风险评估（包含筛查性近视判断）
     * 
     * @param bareVision 裸眼视力
     * @param sphere 球镜度数
     * @param cylinder 柱镜度数
     * @return 详细的风险评估描述
     */
    public static String getDetailedRiskAssessment(BigDecimal bareVision, BigDecimal sphere, BigDecimal cylinder) {
        if (bareVision == null) {
            return "视力数据缺失";
        }

        StringBuilder assessment = new StringBuilder();
        
        // 获取基础预警等级
        String warningLevel = getWarningRiskLevel(bareVision);
        assessment.append(warningLevel);

        // 如果是筛查性近视，添加标注
        if (isMyopiaScreening(bareVision, sphere, cylinder)) {
            assessment.append("（筛查性近视）");
        }

        return assessment.toString();
    }

    /**
     * 判断是否需要预警
     * 标准：裸眼视力 < 5.0
     * 
     * @param bareVision 裸眼视力
     * @return true-需要预警，false-不需要预警
     */
    public static boolean needWarning(BigDecimal bareVision) {
        if (bareVision == null) {
            return false;
        }
        return bareVision.compareTo(NORMAL_VISION_THRESHOLD) < 0;
    }

    /**
     * 将带符号的字符串转换为 BigDecimal
     * 例如："+1.25" -> 1.25, "-0.50" -> -0.50, "4.9" -> 4.9
     * 
     * @param value 带符号的字符串值
     * @return 转换后的 BigDecimal
     */
    public static BigDecimal parseVisionValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            // 直接解析，支持 + 和 - 号
            return new BigDecimal(value);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 根据数值和符号标识生成带符号的字符串
     * 例如：1.25, sign=1 -> "+1.25"
     * 
     * @param value 数值
     * @param sign 符号标识 (0-无，1-正，2-负)
     * @return 带符号的字符串
     */
    public static String formatVisionValue(BigDecimal value, Integer sign) {
        if (value == null) {
            return null;
        }
        
        String numStr = value.toString();
        
        if (sign == null || sign == 0) {
            // 无符号，直接返回数值（如果是负数保留负号）
            return numStr;
        } else if (sign == 1) {
            // 正号
            if (!numStr.startsWith("-") && !numStr.startsWith("+")) {
                return "+" + numStr;
            }
            return numStr;
        } else if (sign == 2) {
            // 负号
            if (!numStr.startsWith("-")) {
                return "-" + numStr;
            }
            return numStr;
        }
        
        return numStr;
    }
}
