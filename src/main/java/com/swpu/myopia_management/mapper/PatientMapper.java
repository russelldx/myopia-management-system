package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.model.dto.PatientQueryCommonDTO;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.dto.PatientListQueryDTO;
import com.swpu.myopia_management.model.vo.PatientVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface PatientMapper extends BaseMapper<Patient> {

    /**
     * 获取已接诊的患者ID列表（通过预约记录表）
     *
     * @param queryDTO 查询条件
     * @return 患者ID列表
     */
    List<String> getAdmittedPatientIds(@Param("query") PatientListQueryDTO queryDTO);

    /**
     * 根据患者ID列表分页查询患者信息
     *
     * @param page 分页对象
     * @param patientIds 患者ID列表
     * @return 分页结果
     */
    Page<Patient> selectByIdsPage(@Param("page") Page<Patient> page, @Param("patientIds") List<String> patientIds);

    /**
     * 分页查询患者列表及其预约记录
     *
     * @param page 分页对象
     * @param queryDTO 查询条件
     * @return 患者VO分页结果
     */
    Page<PatientVO> selectPatientWithAppointmentPage(@Param("page") Page<PatientVO> page, @Param("query") PatientQueryCommonDTO queryDTO);
}