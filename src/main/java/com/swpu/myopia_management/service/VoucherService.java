package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.SendCouponRequestDTO;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.model.vo.VoucherVO;

import java.util.List;

/**
 * 公益券表服务接口
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
public interface VoucherService extends IService<Voucher> {

    /**
     * 发放公益券
      * @param requestDTO 发放公益券请求参数
     */
    void sendCoupon(SendCouponRequestDTO requestDTO);

    /**
     * 获取机构已发放公益券列表
      * @param institutionId 机构ID
     * @return 公益券列表
     */
    List<VoucherVO> getVouchers(String institutionId);

    void changeVoucherStatusToExpired(String voucherId);
}