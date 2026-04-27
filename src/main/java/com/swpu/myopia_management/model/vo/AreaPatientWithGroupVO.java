package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 区域患者VO（管理员端公益礼包发放使用）
 */
@Data
@Schema(description = "已分组区域患者信息")
@AllArgsConstructor
@NoArgsConstructor
public class AreaPatientWithGroupVO {

    @Schema(description = "患者ID")
    private String id;

    @Schema(description = "患者姓名")
    private String name;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "出生日期")
    private String birthDate;

    @Schema(description = "所在学校名称")
    private String schoolName;

    @Schema(description = "所属分组ID列表")
    private List<String> researchGroupIds;

    @Schema(description = "所属分组名称列表")
    private List<String> researchGroupNames;
}
