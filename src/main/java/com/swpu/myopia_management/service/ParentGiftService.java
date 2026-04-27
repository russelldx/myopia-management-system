package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.ParentGift;
import com.swpu.myopia_management.model.vo.ParentGiftVO;

import java.util.List;

/**
 * 家长礼包关联表服务接口
 */
public interface ParentGiftService extends IService<ParentGift> {

    /**
     * 给患者发放公益礼包领取资格
     * @param patientId     患者ID
     * @param serviceTypeId 服务类型ID
     */
    void grantPublicityPackage(String patientId, Long serviceTypeId);

    /**
     * 撤销患者公益礼包领取资格
     * @param patientId     患者ID
     * @param serviceTypeId 服务类型ID
     */
    void revokePublicityPackage(String patientId, Long serviceTypeId);

    /**
     * 家长查看可领取礼包列表（未领取状态）
     * @param phone 家长手机号
     * @return 可领取礼包列表
     */
    List<ParentGiftVO> getClaimableGifts(String phone);

    /**
     * 家长查看已领取礼包列表（已领取/已使用状态）
     * @param phone 家长手机号
     * @return 已领取礼包列表
     */
    List<ParentGiftVO> getClaimedGifts(String phone);

    /**
     * 家长查看礼包详情
     * @param id 家长礼包关联记录ID
     * @return 礼包详情
     */
    ParentGiftVO getGiftDetail(Long id);

    /**
     * 家长领取礼包
     * @param id 家长礼包关联记录ID
     */
    void claimGift(Long id);

    /**
     * 医生核销公益礼包
     * @param voucherCode    券码
     * @param verifier       核销人（可选，为空则取当前登录医生姓名）
     * @param verifyLocation 核销地点（可选，为空则取当前医生所属机构名称）
     */
    void verifyGift(String voucherCode, String verifier, String verifyLocation);
}
