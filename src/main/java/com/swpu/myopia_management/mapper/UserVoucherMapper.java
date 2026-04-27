package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.UserVoucher;
import com.swpu.myopia_management.model.vo.UserVoucherVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户优惠券关联表 Mapper 接口
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Mapper
public interface UserVoucherMapper extends BaseMapper<UserVoucher> {

    /**
     * 获取用户在指定机构的优惠券
     *
     * @param userId 用户ID
     * @param type   优惠券类型 （可选）
     * @param status 优惠券状态（可选）
     * @return  优惠券
     */
    List<UserVoucherVO> getVoucher(String userId, Integer type, Integer status);
}