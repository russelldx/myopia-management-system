package com.swpu.myopia_management.model.vo;

import com.swpu.myopia_management.model.entity.TreatmentDetail;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 家长端综合报告VO
 * 对应图片中的"综合报告"内容，仅包含家长关心的核心信息
 *
 */
@Data
@Schema(description = "家长端综合报告VO")
public class ParentReportVO {

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "出生日期")
    private LocalDateTime birthDate;

    @Schema(description = "联系方式")
    private String phone;

    @Schema(description = "学校")
    private String school;

    @Schema(description = "班级")
    private String clazz;

    /**
     * 当前采用的防控手段（干预方案）
     */
    @Schema(description = "当前采用的防控手段/干预方案")
    private String interventionMeasures;

    /**
     * 图表数据点列表 - 用于眼轴累计变化折线图和眼轴增长速度对比折线图
     * 每个点包含所有图表生成所需的信息
     */
    @Schema(description = "图表数据点列表")
    private List<AxialLengthDataPointVO> chartPoints;

    /**
     * 风险分析
     */
    @Schema(description = "风险分析")
    private String Analysis;

    /**
     * 视光档案详情
     */
    @Schema(description = "视光档案详情")
    private OpticalArchiveDetailVO archiveDetail;

    @Schema(description = "研究分组名称列表")
    private List<String> researchGroupNames;

}