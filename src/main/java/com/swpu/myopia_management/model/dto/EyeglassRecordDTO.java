package com.swpu.myopia_management.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 配镜记录DTO
 * 用于新增配镜记录的请求参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EyeglassRecordDTO {

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 医疗机构ID
     */
    private String institutionId;

    /**
     * 配镜产品名称
     */
    private String productName;

    /**
     * 镜架型号
     */
    private String frameModel;

    /**
     * 镜片型号
     */
    private String lensModel;

    /**
     * 镜片类型
     */
    private String lensType;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 总价格
     */
    private BigDecimal totalPrice;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 右眼处方信息
     */
    private PrescriptionDTO rightPrescription;

    /**
     * 左眼处方信息
     */
    private PrescriptionDTO leftPrescription;

    /**
     * 处方DTO（左右眼通用）
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionDTO {
        /**
         * 球镜度数
         */
        private BigDecimal sphere;

        /**
         * 柱镜度数
         */
        private BigDecimal cylinder;

        /**
         * 轴向
         */
        private Integer axis;

        /**
         * 矫正视力
         */
        private String visualAcuity;

        /**
         * ADD（老花附加度数）
         */
        private BigDecimal add;
    }
}