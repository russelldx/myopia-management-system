package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.common.ResultCode;
import com.swpu.myopia_management.constant.ParentGiftStatusEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.DoctorMapper;
import com.swpu.myopia_management.mapper.GiftMapper;
import com.swpu.myopia_management.mapper.ParentGiftMapper;
import com.swpu.myopia_management.mapper.ParentMapper;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.ParentGiftVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.ParentGiftPrefix;
import com.swpu.myopia_management.service.ParentGiftService;
import com.swpu.myopia_management.util.BarcodeUtil;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 家长礼包关联表服务实现类
 */
@Slf4j
@Service
public class ParentGiftServiceImpl extends ServiceImpl<ParentGiftMapper, ParentGift> implements ParentGiftService {

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private GiftMapper giftMapper;

    @Resource
    private ParentMapper parentMapper;

    @Resource
    private IdentifierGenerator identifierGenerator;

    @Resource
    private RedisService redisService;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private com.swpu.myopia_management.mapper.InstitutionMapper institutionMapper;

    /**
     * 给患者发放公益礼包领取资格
     * @param patientId     患者ID
     * @param serviceTypeId 服务类型ID
     */
    @Override
    public void grantPublicityPackage(String patientId, Long serviceTypeId) {
        Patient patient = patientMapper.selectById(patientId);

        Gift gift = giftMapper.selectById(serviceTypeId);
        if (gift == null || gift.getStatus() != 1) {
            throw new BusinessException("公益礼包不存在或已禁用");
        }

        Long count = this.lambdaQuery()
                .eq(ParentGift::getPatientId, patientId)
                .eq(ParentGift::getGiftId, serviceTypeId)
                .count();
        if (count > 0) {
            throw new BusinessException("该患者已获得此公益礼包领取资格");
        }

        String parentId = patient.getParentId();
        if (parentId == null) {
            throw new BusinessException("患者未关联家长信息");
        }
        Parent parent = parentMapper.selectById(parentId);
        if (parent == null) {
            throw new BusinessException("家长信息不存在");
        }

        ParentGift parentGift = ParentGift.builder()
                .parentId(parentId)
                .parentPhone(parent.getPhone())
                .patientId(patientId)
                .patientName(patient.getName())
                .giftId(serviceTypeId)
                .status(ParentGiftStatusEnum.UNCLAIMED.getCode())
                .build();
        parentGift.setVoucherCode(identifierGenerator.nextUUID(parentGift).substring(0, 20));
        this.save(parentGift);

        // 清理该家长的可领取礼包列表缓存
        clearCacheByPhone(parent.getPhone());
        clearStatisticsCache();

        log.info("成功给患者{}发放公益礼包{}领取资格", patientId, serviceTypeId);
    }

    /**
     * 撤销患者公益礼包领取资格
     * @param patientId     患者ID
     * @param serviceTypeId 服务类型ID
     */
    @Override
    public void revokePublicityPackage(String patientId, Long serviceTypeId) {
        ParentGift parentGift = this.lambdaQuery()
                .eq(ParentGift::getPatientId, patientId)
                .eq(ParentGift::getGiftId, serviceTypeId)
                .one();

        if (parentGift == null) {
            throw new BusinessException("未找到该患者的公益礼包领取资格");
        }

        if (parentGift.getStatus().equals(ParentGiftStatusEnum.USED.getCode())) {
            throw new BusinessException("该公益礼包已使用，无法撤销");
        }

        this.removeById(parentGift.getId());

        // 清理该家长的缓存 + 详情缓存
        clearCacheByPhone(parentGift.getParentPhone());
        redisService.delete(ParentGiftPrefix.DETAIL_BY_ID, String.valueOf(parentGift.getId()));
        clearStatisticsCache();

        log.info("成功撤销患者{}的公益礼包{}领取资格", patientId, serviceTypeId);
    }


    /**
     * 获取可领取的礼包列表
     * @param phone 家长ID
     * @return 可领取的礼包列表
     */
    @Override
    public List<ParentGiftVO> getClaimableGifts(String phone) {
        // 先从缓存获取
        List<ParentGiftVO> cached = redisService.getList(ParentGiftPrefix.CLAIMABLE_BY_PHONE, phone, ParentGiftVO.class);
        if (cached != null) {
            return cached;
        }
        // 缓存不存在，从数据库查询
        List<ParentGift> parentGifts = this.lambdaQuery()
                .eq(ParentGift::getParentPhone, phone)
                .eq(ParentGift::getStatus, ParentGiftStatusEnum.UNCLAIMED.getCode())
                .orderByDesc(ParentGift::getCreatedAt)
                .list();
        List<ParentGiftVO> result = buildParentGiftVOList(parentGifts);
        // 写入缓存
        redisService.setList(ParentGiftPrefix.CLAIMABLE_BY_PHONE, phone, result);
        return result;
    }

    /**
     * 获取已领取的礼包列表
     * @param phone 家长ID
     * @return 已领取的礼包列表
     */
    @Override
    public List<ParentGiftVO> getClaimedGifts(String phone) {
        // 先从缓存获取
        List<ParentGiftVO> cached = redisService.getList(ParentGiftPrefix.CLAIMED_BY_PHONE, phone, ParentGiftVO.class);
        if (cached != null) {
            return cached;
        }
        // 缓存不存在，从数据库查询
        List<ParentGift> parentGifts = this.lambdaQuery()
                .eq(ParentGift::getParentPhone, phone)
                .ne(ParentGift::getStatus, ParentGiftStatusEnum.UNCLAIMED.getCode())
                .orderByDesc(ParentGift::getClaimTime)
                .list();
        List<ParentGiftVO> result = buildParentGiftVOList(parentGifts);
        // 写入缓存
        redisService.setList(ParentGiftPrefix.CLAIMED_BY_PHONE, phone, result);
        return result;
    }

    /**
     * 获取礼包详情
     * @param id 礼包记录ID
     * @return 礼包详情
     */
    @Override
    public ParentGiftVO getGiftDetail(Long id) {
        // 先从缓存获取
        ParentGiftVO cached = redisService.get(ParentGiftPrefix.DETAIL_BY_ID, String.valueOf(id), ParentGiftVO.class);
        if (cached != null) {
            return cached;
        }
        // 缓存不存在，从数据库查询
        ParentGift parentGift = this.getById(id);
        if (parentGift == null || parentGift.getStatus().equals(ParentGiftStatusEnum.UNCLAIMED.getCode())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户未持有该礼包");
        }
        Gift gift = giftMapper.selectById(parentGift.getGiftId());
        ParentGiftVO result = buildParentGiftVO(parentGift, gift);
        // 写入缓存
        redisService.set(ParentGiftPrefix.DETAIL_BY_ID, String.valueOf(id), result);
        return result;
    }

    /**
     * 领取礼包
     * @param id 礼包记录ID
     */
    @Override
    public void claimGift(Long id) {
        ParentGift parentGift = this.getById(id);
        if (parentGift == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "礼包记录不存在");
        }

        if (!parentGift.getStatus().equals(ParentGiftStatusEnum.UNCLAIMED.getCode())) {
            throw new BusinessException("该礼包已领取");
        }

        parentGift.setStatus(ParentGiftStatusEnum.CLAIMED.getCode());
        parentGift.setClaimTime(LocalDateTime.now());
        this.updateById(parentGift);

        // 清理该家长的列表缓存 + 该记录详情缓存
        clearCacheByPhone(parentGift.getParentPhone());
        redisService.delete(ParentGiftPrefix.DETAIL_BY_ID, String.valueOf(id));
        clearStatisticsCache();

        log.info("家长成功领取礼包，记录ID：{}", id);
    }

    /**
     * 医生核销公益礼包
     * @param voucherCode    券码
     * @param verifier       核销人（可选，为空则取当前登录医生姓名）
     * @param verifyLocation 核销地点（可选，为空则取当前医生所属机构名称）
     */
    @Override
    public void verifyGift(String voucherCode, String verifier, String verifyLocation) {
        // 根据券码查找礼包记录
        ParentGift parentGift = this.lambdaQuery()
                .eq(ParentGift::getVoucherCode, voucherCode)
                .one();
        if (parentGift == null) {
            throw new BusinessException("券码无效，未找到对应的礼包记录");
        }

        // 状态校验：只有"已领取"状态才能核销
        if (parentGift.getStatus().equals(ParentGiftStatusEnum.USED.getCode())) {
            throw new BusinessException("该礼包已核销，请勿重复操作");
        }
        if (!parentGift.getStatus().equals(ParentGiftStatusEnum.CLAIMED.getCode())) {
            throw new BusinessException("当前礼包状态不支持核销");
        }

        // 查询当前登录医生信息（核销人 + 核销地点兜底）
        String loginPhone = StpUtil.getLoginIdAsString();
        Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>()
                        .eq(Doctor::getPhone, loginPhone));

        // 确定核销人：优先使用手动输入，为空则取当前登录医生姓名
        String actualVerifier = (verifier != null && !verifier.trim().isEmpty())
                ? verifier
                : (doctor != null ? doctor.getName() : loginPhone);

        // 确定核销地点：优先使用手动输入，为空则取当前医生所属机构名称
        String actualLocation = verifyLocation;
        if (actualLocation == null || actualLocation.trim().isEmpty()) {
            if (doctor != null && doctor.getInstitutionId() != null) {
                Institution institution = institutionMapper.selectById(doctor.getInstitutionId());
                if (institution != null) {
                    actualLocation = institution.getName();
                }
            }
        }

        // 更新礼包状态为已使用，写入核销信息
        parentGift.setStatus(ParentGiftStatusEnum.USED.getCode());
        parentGift.setVerifier(actualVerifier);
        parentGift.setVerifyTime(LocalDateTime.now());
        parentGift.setVerifyLocation(actualLocation);
        parentGift.setVerifyInstitutionId(doctor != null ? doctor.getInstitutionId() : null);
        this.updateById(parentGift);

        // 清理缓存
        clearCacheByPhone(parentGift.getParentPhone());
        redisService.delete(ParentGiftPrefix.DETAIL_BY_ID, String.valueOf(parentGift.getId()));
        clearStatisticsCache();

        log.info("礼包核销成功，券码：{}，核销人：{}，核销地点：{}", voucherCode, actualVerifier, actualLocation);
    }

    /**
     * 清理指定家长手机号相关的所有列表缓存
     */
    private void clearCacheByPhone(String phone) {
        redisService.delete(ParentGiftPrefix.CLAIMABLE_BY_PHONE, phone);
        redisService.delete(ParentGiftPrefix.CLAIMED_BY_PHONE, phone);
    }

    /**
     * 清理统计相关缓存
     */
    private void clearStatisticsCache() {
        redisService.deleteByPattern(ParentGiftPrefix.ADMIN_STATISTICS);
        redisService.deleteByPattern(ParentGiftPrefix.DOCTOR_VERIFY_STATS);
        redisService.deleteByPattern(ParentGiftPrefix.VERIFY_RECORD_PAGE);
        redisService.deleteByPattern(ParentGiftPrefix.CLAIM_RECORD_PAGE);
        redisService.deleteByPattern(ParentGiftPrefix.AREA_PATIENT_LIST);
    }

    private List<ParentGiftVO> buildParentGiftVOList(List<ParentGift> parentGifts) {
        if (CollectionUtil.isEmpty(parentGifts)) {
            return ListUtil.empty();
        }
        List<Long> giftIds = parentGifts.stream().map(ParentGift::getGiftId).collect(Collectors.toList());
        Map<Long, Gift> giftMap = giftMapper.selectBatchIds(giftIds).stream().collect(Collectors.toMap(Gift::getId, gift -> gift));
        return parentGifts.stream().map(parentGift -> buildParentGiftVO(parentGift, giftMap.get(parentGift.getGiftId()))).collect(Collectors.toList());
    }

    private ParentGiftVO buildParentGiftVO(ParentGift parentGift, Gift gift) {
        ParentGiftVO parentGiftVO = new ParentGiftVO();
        BeanUtil.copyProperties(parentGift, parentGiftVO);
        parentGiftVO.setServiceName(gift.getServiceName());
        parentGiftVO.setGiftName(gift.getGiftName());
        parentGiftVO.setContent(gift.getContent());
        parentGiftVO.setTargetAudience(gift.getTargetAudience());
        parentGiftVO.setValue(gift.getValue());
        // 已领取或已使用状态时，生成条形码
        if (parentGift.getStatus().equals(ParentGiftStatusEnum.CLAIMED.getCode())
                || parentGift.getStatus().equals(ParentGiftStatusEnum.USED.getCode())) {
            parentGiftVO.setBarcodeBase64(BarcodeUtil.generateBarcodeBase64(parentGift.getVoucherCode()));
        }
        return parentGiftVO;
    }
}
