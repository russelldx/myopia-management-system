package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 视功能检查记录创建DTO
 *
 */
@Data
@Schema(description = "视功能检查记录创建DTO")
public class VisualFunctionTestCreateDTO {

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "检查日期")
    private LocalDate examDate;

    @Schema(description = "Worth 4 点检查 - 远")
    private String worth4DotDistant;

    @Schema(description = "Worth 4 点检查 - 近")
    private String worth4DotNear;

    @Schema(description = "远立体视")
    private String distantStereoVision;

    @Schema(description = "近立体视")
    private String nearStereoVision;

    @Schema(description = "遮盖实验")
    private String coverTest;

    @Schema(description = "远眼位")
    private String distancePhoria;

    @Schema(description = "近眼位")
    private String nearPhoria;

    @Schema(description = "集合近点 (cm)")
    private String npc;

    @Schema(description = "远距BI")
    private String distanceBi;

    @Schema(description = "远距BO")
    private String distanceBo;

    @Schema(description = "近距BI")
    private String nearBi;

    @Schema(description = "近距BO")
    private String nearBo;

    @Schema(description = "加+1.00结果")
    private String addPlus100;

    @Schema(description = "加-1.00结果")
    private String addMinus100;

    @Schema(description = "AC/A值")
    private BigDecimal acaRatio;

    @Schema(description = "NRA值")
    private BigDecimal nra;

    @Schema(description = "BCC值")
    private BigDecimal bcc;

    @Schema(description = "PRA值")
    private BigDecimal pra;

    @Schema(description = "右眼调节幅度")
    private BigDecimal odAccommodationAmplitude;

    @Schema(description = "左眼调节幅度")
    private BigDecimal osAccommodationAmplitude;

    @Schema(description = "双眼调节幅度")
    private BigDecimal ouAccommodationAmplitude;

    @Schema(description = "右眼调节灵敏度")
    private BigDecimal odAccommodationFacility;

    @Schema(description = "左眼调节灵敏度")
    private BigDecimal osAccommodationFacility;

    @Schema(description = "双眼调节灵敏度")
    private BigDecimal ouAccommodationFacility;

    @Schema(description = "视功能诊断结果")
    private String visualFunctionDiagnosis;
}