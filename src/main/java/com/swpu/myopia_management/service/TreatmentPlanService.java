package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.InterventionGenerateDTO;
import com.swpu.myopia_management.model.entity.AppointmentSchedule;
import com.swpu.myopia_management.model.entity.TreatmentPlan;
import com.swpu.myopia_management.model.vo.InterventionVO;
import org.springframework.scheduling.annotation.Async;

import java.math.BigDecimal;
import java.util.List;

/**
 * 干预治疗方案主表服务接口
 */
public interface TreatmentPlanService extends IService<TreatmentPlan> {

    /**
     * 生成干预方案
     *
     * @param interventionGenerateDTO 干预生成参数
     */
    void generateInterventionPlan(InterventionGenerateDTO interventionGenerateDTO);

    /**
     * 查询干预方案
     * @param patientId 患者ID
     * @param appointmentScheduleId 预约记录ID
     * @return 干预方案VO
     */
    InterventionVO queryInterventionPlan(String patientId, String appointmentScheduleId);

    /**
     * 根据轴长和角膜曲率计算轴率比
      * @param axisLength 眼轴长度
     * @param cornealCurvature 角膜曲率
     * @return 轴率比
     */
    BigDecimal calculateAxisRateRatio(Double axisLength, Double cornealCurvature);

    /**
     * 更新干预方案
     *
     * @param interventionGenerateDTO 干预生成参数
     */
    void updateInterventionPlan(InterventionGenerateDTO interventionGenerateDTO);

    /**
     * 查询最新干预方案
     * @param patientId 患者ID
     * @return 干预方案VO
     */
    InterventionVO queryLatestInterventionPlan(String patientId);

    @Async("taskExecutor")
    void asyncMethod(AppointmentSchedule appointmentSchedule, TreatmentPlan treatmentPlan);

    /**
     * 查询历史干预方案
     * @param patientId 患者 ID
     * @return 干预方案 VO
     */
    List<InterventionVO> queryHistoryInterventionPlans(String patientId);
    
    /**
     * 根据 ID 查询干预记录
     * @param id 干预记录 ID
     * @return 干预方案 VO
     */
    InterventionVO queryInterventionPlanById(String id);
}