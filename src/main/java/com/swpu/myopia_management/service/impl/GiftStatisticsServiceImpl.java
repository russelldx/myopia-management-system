package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.constant.ParentGiftStatusEnum;
import com.swpu.myopia_management.mapper.DoctorMapper;
import com.swpu.myopia_management.mapper.GiftMapper;
import com.swpu.myopia_management.mapper.InstitutionMapper;
import com.swpu.myopia_management.mapper.ParentGiftMapper;
import com.swpu.myopia_management.model.entity.Doctor;
import com.swpu.myopia_management.model.entity.Gift;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.entity.ParentGift;
import com.swpu.myopia_management.model.vo.GiftClaimRecordVO;
import com.swpu.myopia_management.model.vo.GiftGroupStatisticsVO;
import com.swpu.myopia_management.model.vo.GiftStatisticsVO;
import com.swpu.myopia_management.model.vo.GiftTypeStatisticsVO;
import com.swpu.myopia_management.model.vo.GiftVerifyRecordExcelVO;
import com.swpu.myopia_management.model.vo.GiftVerifyRecordVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.ParentGiftPrefix;
import com.swpu.myopia_management.service.GiftStatisticsService;
import com.swpu.myopia_management.util.RegionUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.alibaba.excel.EasyExcel;

/**
 * 公益礼包统计服务实现类
 */
@Slf4j
@Service
public class GiftStatisticsServiceImpl implements GiftStatisticsService {

    @Resource
    private ParentGiftMapper parentGiftMapper;

    @Resource
    private GiftMapper giftMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private InstitutionMapper institutionMapper;

    @Resource
    private RedisService redisService;

    private static final String EXCEL_NAME = "核销记录";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    // ==================== 管理员统计 ====================

    @Override
    public GiftStatisticsVO getAdminStatisticsToday(String areaCode) {
        return getAdminStatistics("today", LocalDate.now().atStartOfDay(), areaCode);
    }

    @Override
    public GiftStatisticsVO getAdminStatisticsMonthly(String areaCode) {
        return getAdminStatistics("monthly", LocalDate.now().withDayOfMonth(1).atStartOfDay(), areaCode);
    }

    @Override
    public GiftStatisticsVO getAdminStatisticsTotal(String areaCode) {
        return getAdminStatistics("total", null, areaCode);
    }

    // ==================== 医院端核销统计 ====================

    @Override
    public List<GiftGroupStatisticsVO> getDoctorVerifyStatisticsToday() {
        return getDoctorVerifyStatistics("today", LocalDate.now().atStartOfDay());
    }

    @Override
    public List<GiftGroupStatisticsVO> getDoctorVerifyStatisticsMonthly() {
        return getDoctorVerifyStatistics("monthly", LocalDate.now().withDayOfMonth(1).atStartOfDay());
    }

    @Override
    public List<GiftGroupStatisticsVO> getDoctorVerifyStatisticsTotal() {
        return getDoctorVerifyStatistics("total", null);
    }

    // ==================== 记录列表 ====================

    @Override
    public IPage<GiftVerifyRecordVO> getVerifyRecordPage(int pageNum, int pageSize, String groupId, Long giftId, String areaCode) {
        // 缓存key: areaCode:pageNum:pageSize:groupId:giftId
        String cacheKey = (areaCode != null ? areaCode : "all") + ":" + pageNum + ":" + pageSize + ":" + (groupId != null ? groupId : "all") + ":" + (giftId != null ? giftId : "all");
        IPage<GiftVerifyRecordVO> cached = redisService.get(ParentGiftPrefix.VERIFY_RECORD_PAGE, cacheKey, IPage.class);
        if (cached != null) {
            return cached;
        }

        List<Long> filterGiftIds = resolveFilterGiftIds(groupId, giftId);
        if (filterGiftIds != null && filterGiftIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        LambdaQueryWrapper<ParentGift> query = buildVerifyRecordQuery(filterGiftIds, areaCode);
        IPage<ParentGift> parentGiftPage = parentGiftMapper.selectPage(new Page<>(pageNum, pageSize), query);
        Map<Long, Gift> giftMap = batchQueryGiftMap(parentGiftPage.getRecords());

        IPage<GiftVerifyRecordVO> result = parentGiftPage.convert(record -> {
            GiftVerifyRecordVO vo = new GiftVerifyRecordVO();
            BeanUtil.copyProperties(record, vo);
            Gift gift = giftMap.get(record.getGiftId());
            if (gift != null) {
                vo.setGroupId(gift.getGroupId());
                vo.setServiceName(gift.getServiceName());
                vo.setGiftName(gift.getGiftName());
            }
            return vo;
        });

        redisService.set(ParentGiftPrefix.VERIFY_RECORD_PAGE, cacheKey, result);
        return result;
    }

    @Override
    public IPage<GiftClaimRecordVO> getClaimRecordPage(int pageNum, int pageSize, String groupId, Long giftId, String areaCode) {
        // 缓存key: areaCode:pageNum:pageSize:groupId:giftId
        String cacheKey = (areaCode != null ? areaCode : "all") + ":" + pageNum + ":" + pageSize + ":" + (groupId != null ? groupId : "all") + ":" + (giftId != null ? giftId : "all");
        IPage<GiftClaimRecordVO> cached = redisService.get(ParentGiftPrefix.CLAIM_RECORD_PAGE, cacheKey, IPage.class);
        if (cached != null) {
            return cached;
        }

        List<Long> filterGiftIds = resolveFilterGiftIds(groupId, giftId);
        if (filterGiftIds != null && filterGiftIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        LambdaQueryWrapper<ParentGift> query = new LambdaQueryWrapper<ParentGift>()
                .isNotNull(ParentGift::getClaimTime);
        if (filterGiftIds != null) {
            query.in(ParentGift::getGiftId, filterGiftIds);
        }
        applyAreaFilter(query, areaCode);
        query.orderByDesc(ParentGift::getClaimTime);

        IPage<ParentGift> parentGiftPage = parentGiftMapper.selectPage(new Page<>(pageNum, pageSize), query);
        Map<Long, Gift> giftMap = batchQueryGiftMap(parentGiftPage.getRecords());

        IPage<GiftClaimRecordVO> result = parentGiftPage.convert(record -> {
            GiftClaimRecordVO vo = new GiftClaimRecordVO();
            BeanUtil.copyProperties(record, vo);
            Gift gift = giftMap.get(record.getGiftId());
            if (gift != null) {
                vo.setGroupId(gift.getGroupId());
                vo.setServiceName(gift.getServiceName());
                vo.setGiftName(gift.getGiftName());
            }
            return vo;
        });

        redisService.set(ParentGiftPrefix.CLAIM_RECORD_PAGE, cacheKey, result);
        return result;
    }

    // ==================== 私有方法 ====================

    /**
     * 管理员统计（按时间范围，支持区域过滤）
     *
     * @param period    缓存子key: today/monthly/total
     * @param startTime 时间下限（null表示不限）
     * @param areaCode  区域代码（null表示超级管理员查看全部）
     */
    private GiftStatisticsVO getAdminStatistics(String period, LocalDateTime startTime, String areaCode) {
        String cacheKey = period + (areaCode != null ? ":" + areaCode : "");
        GiftStatisticsVO cached = redisService.get(ParentGiftPrefix.ADMIN_STATISTICS, cacheKey, GiftStatisticsVO.class);
        if (cached != null) {
            return cached;
        }

        // 区域无机构时直接返回空结果
        List<String> areaInstitutionIds = areaCode != null ? getInstitutionIdsByAreaCode(areaCode) : null;
        if (areaInstitutionIds != null && areaInstitutionIds.isEmpty()) {
            return emptyResult();
        }

        // 查询数据
        LambdaQueryWrapper<ParentGift> recordQuery = new LambdaQueryWrapper<>();
        if (areaInstitutionIds != null) {
            recordQuery.in(ParentGift::getVerifyInstitutionId, areaInstitutionIds);
        }
        List<ParentGift> allRecords = parentGiftMapper.selectList(recordQuery);

        List<Gift> allGifts = giftMapper.selectList(null);
        Map<Long, Gift> giftMap = allGifts.stream().collect(Collectors.toMap(Gift::getId, g -> g));

        // 总览
        long claimCount = countInRecords(allRecords, startTime, true);
        long verifyCount = countInRecords(allRecords, startTime, false);

        // 按分组
        Map<String, List<ParentGift>> groupRecordMap = allRecords.stream()
                .filter(r -> giftMap.containsKey(r.getGiftId()))
                .collect(Collectors.groupingBy(r -> giftMap.get(r.getGiftId()).getGroupId()));
        Map<String, String> groupNameMap = allGifts.stream()
                .collect(Collectors.toMap(Gift::getGroupId, Gift::getServiceName, (a, b) -> a));

        List<GiftGroupStatisticsVO> groupStats = new ArrayList<>();
        for (Map.Entry<String, String> entry : groupNameMap.entrySet()) {
            List<ParentGift> records = groupRecordMap.getOrDefault(entry.getKey(), List.of());
            groupStats.add(GiftGroupStatisticsVO.builder()
                    .groupId(entry.getKey())
                    .groupName(entry.getValue())
                    .claimCount(countInRecords(records, startTime, true))
                    .verifyCount(countInRecords(records, startTime, false))
                    .build());
        }

        // 按礼包类型
        Map<Long, List<ParentGift>> giftRecordMap = allRecords.stream()
                .collect(Collectors.groupingBy(ParentGift::getGiftId));

        List<GiftTypeStatisticsVO> giftTypeStats = new ArrayList<>();
        for (Gift gift : allGifts) {
            List<ParentGift> records = giftRecordMap.getOrDefault(gift.getId(), List.of());
            giftTypeStats.add(GiftTypeStatisticsVO.builder()
                    .giftId(gift.getId())
                    .serviceName(gift.getServiceName())
                    .giftName(gift.getGiftName())
                    .claimCount(countInRecords(records, startTime, true))
                    .verifyCount(countInRecords(records, startTime, false))
                    .build());
        }

        GiftStatisticsVO result = GiftStatisticsVO.builder()
                .claimCount(claimCount)
                .verifyCount(verifyCount)
                .groupStats(groupStats)
                .giftTypeStats(giftTypeStats)
                .build();

        redisService.set(ParentGiftPrefix.ADMIN_STATISTICS, cacheKey, result);
        return result;
    }

    /**
     * 医院端核销统计（按时间范围，按分组展示）
     */
    private List<GiftGroupStatisticsVO> getDoctorVerifyStatistics(String period, LocalDateTime startTime) {
        String loginPhone = StpUtil.getLoginIdAsString();
        String institutionId = getInstitutionIdByPhone(loginPhone);
        String cacheKey = (institutionId != null ? institutionId : loginPhone) + ":" + period;

        List<GiftGroupStatisticsVO> cached = redisService.getList(ParentGiftPrefix.DOCTOR_VERIFY_STATS, cacheKey, GiftGroupStatisticsVO.class);
        if (cached != null) {
            return cached;
        }

        LambdaQueryWrapper<ParentGift> query = new LambdaQueryWrapper<ParentGift>()
                .eq(ParentGift::getStatus, ParentGiftStatusEnum.USED.getCode());
        if (institutionId != null) {
            query.eq(ParentGift::getVerifyInstitutionId, institutionId);
        }
        List<ParentGift> verifiedRecords = parentGiftMapper.selectList(query);

        List<Gift> allGifts = giftMapper.selectList(null);
        Map<Long, Gift> giftMap = allGifts.stream().collect(Collectors.toMap(Gift::getId, g -> g));
        Map<String, String> groupNameMap = allGifts.stream()
                .collect(Collectors.toMap(Gift::getGroupId, Gift::getServiceName, (a, b) -> a));

        Map<String, List<ParentGift>> groupRecordMap = verifiedRecords.stream()
                .filter(r -> giftMap.containsKey(r.getGiftId()))
                .collect(Collectors.groupingBy(r -> giftMap.get(r.getGiftId()).getGroupId()));

        List<GiftGroupStatisticsVO> result = new ArrayList<>();
        for (Map.Entry<String, String> entry : groupNameMap.entrySet()) {
            List<ParentGift> records = groupRecordMap.getOrDefault(entry.getKey(), List.of());
            result.add(GiftGroupStatisticsVO.builder()
                    .groupId(entry.getKey())
                    .groupName(entry.getValue())
                    .verifyCount(countInRecords(records, startTime, false))
                    .build());
        }

        redisService.setList(ParentGiftPrefix.DOCTOR_VERIFY_STATS, cacheKey, result);
        return result;
    }

    /**
     * 区域过滤：通过 areaCode 获取该区域的机构ID列表，过滤 verifyInstitutionId
     * areaCode 为 null 时不做过滤（超级管理员看全部）
     */
    private void applyAreaFilter(LambdaQueryWrapper<ParentGift> query, String areaCode) {
        if (areaCode == null || areaCode.trim().isEmpty()) {
            return;
        }
        List<String> institutionIds = getInstitutionIdsByAreaCode(areaCode);
        if (institutionIds.isEmpty()) {
            // 该区域没有机构，后续查询结果自然为空
            return;
        }
        query.in(ParentGift::getVerifyInstitutionId, institutionIds);
    }

    /**
     * 根据区域代码获取该区域的机构ID列表
     */
    private List<String> getInstitutionIdsByAreaCode(String areaCode) {
        String[] names = RegionUtil.getProvinceAndCityNames(areaCode);
        String provinceName = names[0];
        String cityName = names[1];

        LambdaQueryWrapper<Institution> query = new LambdaQueryWrapper<>();
        query.select(Institution::getId);
        if (cityName != null) {
            query.eq(Institution::getCity, cityName);
        } else if (provinceName != null) {
            query.eq(Institution::getProvince, provinceName);
        }

        return institutionMapper.selectList(query).stream()
                .map(Institution::getId)
                .collect(Collectors.toList());
    }

    /**
     * 统计记录数（claim 或 verify）
     *
     * @param isClaim true=统计领取数(claimTime不为空), false=统计核销数(verifyTime不为空)
     */
    private long countInRecords(List<ParentGift> records, LocalDateTime startTime, boolean isClaim) {
        return records.stream()
                .filter(r -> isClaim ? r.getClaimTime() != null : r.getVerifyTime() != null)
                .filter(r -> startTime == null
                        || (isClaim ? !r.getClaimTime().isBefore(startTime) : !r.getVerifyTime().isBefore(startTime)))
                .count();
    }

    /**
     * 返回空统计结果
     */
    private GiftStatisticsVO emptyResult() {
        return GiftStatisticsVO.builder()
                .claimCount(0L)
                .verifyCount(0L)
                .groupStats(List.of())
                .giftTypeStats(List.of())
                .build();
    }

    /**
     * 根据 groupId/giftId 筛选条件解析出 giftId 集合
     */
    private List<Long> resolveFilterGiftIds(String groupId, Long giftId) {
        if (giftId != null) {
            return List.of(giftId);
        }
        if (groupId != null) {
            return giftMapper.selectList(new LambdaQueryWrapper<Gift>()
                            .eq(Gift::getGroupId, groupId))
                    .stream().map(Gift::getId).collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 批量查询 Gift 信息并返回 Map
     */
    private Map<Long, Gift> batchQueryGiftMap(List<ParentGift> records) {
        List<Long> giftIds = records.stream()
                .map(ParentGift::getGiftId).distinct().collect(Collectors.toList());
        return giftIds.isEmpty() ? Map.of()
                : giftMapper.selectBatchIds(giftIds).stream().collect(Collectors.toMap(Gift::getId, g -> g));
    }

    /**
     * 构建核销记录查询条件（状态=已核销 + 礼包过滤 + 区域过滤 + 按核销时间降序）
     */
    private LambdaQueryWrapper<ParentGift> buildVerifyRecordQuery(List<Long> filterGiftIds, String areaCode) {
        LambdaQueryWrapper<ParentGift> query = new LambdaQueryWrapper<ParentGift>()
                .eq(ParentGift::getStatus, ParentGiftStatusEnum.USED.getCode());
        if (filterGiftIds != null) {
            query.in(ParentGift::getGiftId, filterGiftIds);
        }
        applyAreaFilter(query, areaCode);
        query.orderByDesc(ParentGift::getVerifyTime);
        return query;
    }

    /**
     * 根据手机号获取机构ID
     */
    private String getInstitutionIdByPhone(String phone) {
        Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>()
                .eq(Doctor::getPhone, phone));
        if (doctor != null && doctor.getInstitutionId() != null) {
            return doctor.getInstitutionId();
        }
        return null;
    }

    /**
     * 管理员导出核销记录
     * @param groupId  分组ID（可选）
     * @param giftId   礼包ID（可选）
     * @param areaCode 区域代码（区域管理员传入，超级管理员传null）
     * @param outputStream 输出流
     */
    @Override
    public void exportAdminVerifyRecords(String groupId, Long giftId, String areaCode, OutputStream outputStream) {
        List<Long> filterGiftIds = resolveFilterGiftIds(groupId, giftId);
        if (filterGiftIds != null && filterGiftIds.isEmpty()) {
            EasyExcel.write(outputStream, GiftVerifyRecordExcelVO.class)
                    .sheet(EXCEL_NAME)
                    .doWrite(List.of());
            return;
        }
        List<ParentGift> records = parentGiftMapper.selectList(buildVerifyRecordQuery(filterGiftIds, areaCode));
        EasyExcel.write(outputStream, GiftVerifyRecordExcelVO.class)
                .sheet(EXCEL_NAME)
                .doWrite(buildExcelVOList(records));
    }

    /**
     * 将 ParentGift 列表转换为 GiftVerifyRecordExcelVO 列表
     */
    private List<GiftVerifyRecordExcelVO> buildExcelVOList(List<ParentGift> records) {
        if (records == null || records.isEmpty()) {
            return List.of();
        }
        Map<Long, Gift> giftMap = batchQueryGiftMap(records);

        List<GiftVerifyRecordExcelVO> result = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            ParentGift record = records.get(i);
            GiftVerifyRecordExcelVO vo = new GiftVerifyRecordExcelVO();
            BeanUtil.copyProperties(record, vo);
            vo.setSerialNo(i + 1);
            if (record.getVerifyTime() != null) {
                vo.setVerifyTime(record.getVerifyTime().format(DATE_TIME_FORMATTER));
            }
            Gift gift = giftMap.get(record.getGiftId());
            if (gift != null) {
                vo.setServiceType(gift.getServiceName());
                vo.setGiftName(gift.getGiftName());
                vo.setContent(gift.getContent());
                vo.setValue(gift.getValue());
            }
            result.add(vo);
        }
        return result;
    }

}
