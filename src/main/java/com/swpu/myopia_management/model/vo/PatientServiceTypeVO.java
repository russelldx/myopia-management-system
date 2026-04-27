package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 患者可领取礼包VO（医生/区域管理端使用）
 * 继承ServiceTypeVO，增加是否已发放标记
 */
@Schema(description = "患者可领取礼包VO")
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class PatientServiceTypeVO extends ServiceTypeVO {

    @Schema(description = "是否已发放（true-已发放，false-未发放）")
    private Boolean granted;
}
