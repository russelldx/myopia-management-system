package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.ReceiveVoucherRequestDTO;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.entity.UserVoucher;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.model.vo.UserVoucherVO;

import java.util.List;

/**
 * 用户优惠券关联表服务接口
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
public interface UserVoucherService extends IService<UserVoucher> {

    /**
     * 用户领取优惠券
     * @param requestDTO 领取优惠券请求DTO
     */
    void receiveVoucher(ReceiveVoucherRequestDTO requestDTO);

    /**
     * 实际领取优惠券的事务方法（内部调用）
     *
     * @param institutionId 机构ID
     * @param user          用户信息
     * @param voucher       优惠券
     */
    String doReceiveVoucher(String institutionId, User user, Voucher voucher);

    void check(List<UserVoucherVO> userVouchers, String institutionId, Voucher voucher);

    List<UserVoucherVO> getUserVouchers(String userId);

    /**
     * 用户查看优惠券
     * @return 优惠券列表
     */
    List<UserVoucherVO> viewVouchers();

    String autoReceiveVoucher(User user);
}
