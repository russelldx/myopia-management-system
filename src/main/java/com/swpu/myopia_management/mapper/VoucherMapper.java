package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.model.vo.VoucherUsagelVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 公益券表 Mapper 接口
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Mapper
public interface VoucherMapper extends BaseMapper<Voucher> {

    /**
     * 根据公益券id获取机构id
      * @param voucherId 公益券id
     * @return 机构id
     */
    @Select("SELECT institution_id FROM voucher WHERE id = #{voucherId}")
    String getInstitutionId(String voucherId);

    /**
     * 根据公益券id获取公益券类型
     * @param voucherId 公益券id
     * @return 公益券类型
     */
    @Select("SELECT type FROM voucher WHERE id = #{voucherId}")
    Integer getVoucherType(String voucherId);

    /**
     * 根据预约id获取公益券使用情况
     * @param appointmentId 预约id
     * @return 公益券使用情况
     */
    VoucherUsagelVO getVoucherByAppointmentId(String appointmentId);
}