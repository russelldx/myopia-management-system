package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


/**InterventionGenerateDTO
 * 生成干预方案的DTO
 * @author russell
 * @date 2026/2/5
 */
@Schema(description = "干预生成DTO")
@AllArgsConstructor
@Data
public class InterventionGenerateDTO {
    @NotBlank
    @Schema(description = "预约ID")
    private String appointmentScheduleId;

    @NotBlank
    @Schema(description = "患者ID")
    private String patientId;

    @NotBlank
    @Schema(description = "医疗机构ID")
    private String institutionId;

    @Schema(description = "负责医生名称")
    @NotBlank
    private String doctorSignature;

    @NotEmpty
    @Schema(description = "诊断类型(1-远视储备不足 2-近视 3-远视 4-散光 5-弱视),可进行组合,如[2,4]")
    private List<Integer> diagnosisTypes;

    @Schema(description = "轴率比")
    private BigDecimal axisRatioCalculation;

    @Schema(description = "视功能诊断")
    private String visualFunctionDiagnosis;

    @Schema(description = "复查周期规则，可手动输入 单个复查时间代码 或者 医生自定义时间</br>" +
            "<b>一、指定日期（优先级最高）</b></br>" +
            "- YYYY年M月D日：2028年4月21日、2028年4月21号</br>" +
            "- YYYY-MM-DD：2028-04-21、2028-4-21</br>" +
            "- M月D日：4月21日、四月二十一号（自动推断年份）</br>" +
            "- M/D：4/21、04/21（自动推断年份）</br>" +
            "- M-D：4-21、04-21（自动推断年份）</br></br>" +
            "<b>二、相对时间点</b></br>" +
            "- 第X天：第一天、1天、3天</br>" +
            "- 第X周：一周、2周、第三周</br>" +
            "- 第X个月：一个月、第2个月、三个月</br></br>" +
            "<b>三、周期频率</b></br>" +
            "- 每X个月：每2个月、每3个月</br>" +
            "- X-Y个月：2-3个月、2~3个月、2到3个月</br>" +
            "- 每X周：每2周、每4周</br>" +
            "- X-Y周：1-2周、2~3周</br>" +
            "- 每X天：每7天、每14天</br>" +
            "- X-Y天：14-21天、7~14天</br></br>" +
            "<b>四、组合形式</b></br>" +
            "- 第一天、一周、一个月、后续每2-3个月</br></br>" +
            "否则，后台自动根据配镜类型匹配复查时间")
    private Object reviewRule;

    @Schema(description = "是否配镜：0-未配镜，1-已配镜")
    private Integer isGlasses;

    @NotEmpty
    @Schema(description = "子方案详情列表")
    private List<InterventionDetailDTO> detailList;
}
