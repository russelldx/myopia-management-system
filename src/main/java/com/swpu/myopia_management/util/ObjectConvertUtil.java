package com.swpu.myopia_management.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.swpu.myopia_management.constant.InterventionTypeEnum;
import com.swpu.myopia_management.model.entity.TreatmentPlan;
import com.swpu.myopia_management.model.vo.InterventionVO;
import com.swpu.myopia_management.model.vo.StructuredInterventionVO;
/**
 * ObjectConvertUtil
 * 对象转换工具类
 * @author russell
 * @date 2026/3/24
 */
public class ObjectConvertUtil {

    /**
     * 干预方案转换为VO,避免产生循环依赖
     * @param treatmentPlan 干预方案
     * @return InterventionVO
     */
    public static InterventionVO treatmentPlanToVO(TreatmentPlan treatmentPlan, String hospitalName) {
        InterventionVO vo = new InterventionVO();
        BeanUtil.copyProperties(treatmentPlan, vo, "structuredDiagnosis");
        vo.setPlanType(InterventionTypeEnum.getDescriptionByCode(treatmentPlan.getPlanType()));
        vo.setInstitutionName(hospitalName);
        if (treatmentPlan.getStructuredDiagnosis() != null && !treatmentPlan.getStructuredDiagnosis().isEmpty()) {
            try {
                vo.setStructuredDiagnosis(JSONUtil.toBean(treatmentPlan.getStructuredDiagnosis(), StructuredInterventionVO.class));
            } catch (Exception ignored) {
            }
        }
        return vo;
    }
}
