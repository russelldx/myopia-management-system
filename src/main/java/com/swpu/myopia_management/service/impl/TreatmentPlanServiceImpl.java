package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.*;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.AppointmentScheduleMapper;
import com.swpu.myopia_management.mapper.TreatmentPlanMapper;
import com.swpu.myopia_management.model.dto.InterventionDetailDTO;
import com.swpu.myopia_management.model.dto.InterventionGenerateDTO;
import com.swpu.myopia_management.model.entity.AppointmentSchedule;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.TreatmentDetail;
import com.swpu.myopia_management.model.entity.TreatmentPlan;
import com.swpu.myopia_management.model.vo.InterventionVO;
import com.swpu.myopia_management.model.vo.StructuredInterventionVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.HospitalRecordPrefix;
import com.swpu.myopia_management.redis.key.TreatmentPlanPrefix;
import com.swpu.myopia_management.service.HospitalInfoService;
import com.swpu.myopia_management.service.PatientService;
import com.swpu.myopia_management.service.TreatmentDetailService;
import com.swpu.myopia_management.service.TreatmentPlanService;
import com.swpu.myopia_management.util.ObjectConvertUtil;
import com.swpu.myopia_management.util.TimeUtil;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TreatmentPlanServiceImpl extends ServiceImpl<TreatmentPlanMapper, TreatmentPlan> implements TreatmentPlanService {
    @Resource
    private AppointmentScheduleMapper appointmentScheduleMapper;

    @Resource
    private TreatmentDetailService treatmentDetailService;

    @Resource
    private HospitalInfoService hospitalInfoService;

    @Resource
    private IdentifierGenerator identifierGenerator;

    @Resource
    private ApplicationContext applicationContext;

    @Resource
    private RedisService redisService;
    @Resource
    private PatientService patientService;


    /**
     * 查询历史干预方案
     * @param patientId 患者ID
     * @return 干预方案VO列表
     */
    @Override
    public List<InterventionVO> queryHistoryInterventionPlans(String patientId) {
        List<InterventionVO> list = redisService.getList(TreatmentPlanPrefix.getHistoryList, patientId, InterventionVO.class);
        if (list != null) {
            return list;
        }
        List<TreatmentPlan> treatmentPlans = this.list(new LambdaQueryWrapper<TreatmentPlan>()
                .eq(TreatmentPlan::getPatientId, patientId)
                .orderByDesc(TreatmentPlan::getUpdatedAt));
        list = treatmentPlans.stream().map(
                t -> ObjectConvertUtil.treatmentPlanToVO(t,
                    hospitalInfoService.getInfo(t.getInstitutionId()).getName()))
                .collect(Collectors.toList());
        redisService.setList(TreatmentPlanPrefix.getHistoryList, patientId, list);
        return list;
    }

    /**
     * 查询最新干预方案
     * @param patientId 患者ID
     * @return 干预方案VO
     */
    @Override
    public InterventionVO queryLatestInterventionPlan(String patientId) {
        TreatmentPlan treatmentPlan = redisService.get(TreatmentPlanPrefix.latestTreatmentPlan, patientId, TreatmentPlan.class);
        if (treatmentPlan == null) {
            treatmentPlan = this.getOne(new LambdaQueryWrapper<TreatmentPlan>()
                    .eq(TreatmentPlan::getPatientId, patientId)
                    .orderByDesc(TreatmentPlan::getUpdatedAt), false);
            if (treatmentPlan == null) {
                return null;
            }
            redisService.set(TreatmentPlanPrefix.latestTreatmentPlan, patientId, treatmentPlan);
        }
        return ObjectConvertUtil.treatmentPlanToVO(treatmentPlan, hospitalInfoService.getInfo(treatmentPlan.getInstitutionId()).getName());
    }

    /**
     * 查询干预方案
     * @param patientId 患者ID
     * @param appointmentScheduleId 预约记录ID
     * @return 干预方案VO
     */
    @Override
    public InterventionVO queryInterventionPlan(String patientId, String appointmentScheduleId) {
        // 查缓存
        String cacheKey = patientId + ":" + appointmentScheduleId;
        TreatmentPlan treatmentPlan = redisService.get(TreatmentPlanPrefix.treatmentPlan, cacheKey, TreatmentPlan.class);
        if (treatmentPlan == null) {
            // 缓存未命中
            treatmentPlan = this.getOne(new LambdaQueryWrapper<TreatmentPlan>()
                    .eq(TreatmentPlan::getPatientId, patientId)
                    .eq(TreatmentPlan::getAppointmentScheduleId, appointmentScheduleId));
        }
        if (treatmentPlan != null) {
            redisService.set(TreatmentPlanPrefix.treatmentPlan, cacheKey, treatmentPlan);
            return ObjectConvertUtil.treatmentPlanToVO(treatmentPlan, hospitalInfoService.getInfo(treatmentPlan.getInstitutionId()).getName());
        }
        return null;
    }

    @Override
    public BigDecimal calculateAxisRateRatio(Double axisLength, Double cornealCurvature) {
        return new BigDecimal(axisLength * cornealCurvature / 337.5).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInterventionPlan(InterventionGenerateDTO dto) {
        //设置是否配镜
        if(dto.getIsGlasses()!=null){
            Patient patient = patientService.getById(dto.getPatientId());
            patient.setIsGlasses(dto.getIsGlasses());
            patientService.updateById(patient);
        }

        String appointmentScheduleId = dto.getAppointmentScheduleId();
        AppointmentSchedule schedule = appointmentScheduleMapper.selectById(appointmentScheduleId);
        if (schedule == null) {
            throw new BusinessException("预约记录不存在");
        }
        TreatmentPlan existing = this.getOne(new LambdaQueryWrapper<TreatmentPlan>()
                .select(TreatmentPlan::getId)
                .eq(TreatmentPlan::getAppointmentScheduleId, appointmentScheduleId)
                .eq(TreatmentPlan::getInstitutionId, schedule.getInstitutionId())
                .orderByDesc(TreatmentPlan::getUpdatedAt)
                .last("LIMIT 1"));
        if (existing == null) {
            throw new BusinessException("干预方案不存在");
        }
        // 删除原有记录
        treatmentDetailService.remove(new LambdaQueryWrapper<TreatmentDetail>()
                .eq(TreatmentDetail::getPlanId, existing.getId()));
        this.removeById(existing.getId());
        // 生成新记录
        applicationContext.getBean(TreatmentPlanService.class).generateInterventionPlan(dto);
    }

    /**
     * 生成干预方案
     *
     * @param dto 生成参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
//    @NotifyMessage(MessageEnum.REPORT_GENERATE)
    public void generateInterventionPlan(InterventionGenerateDTO dto) {
        // 查询预约记录
        AppointmentSchedule schedule = appointmentScheduleMapper.selectById(dto.getAppointmentScheduleId());
        if (!schedule.getStatus().equals(AppointmentStateEnum.IN_PROGRESS.getCode()) &&
                !schedule.getStatus().equals(AppointmentStateEnum.COMPLETED.getCode())) {
            throw new BusinessException("请先开始诊疗");
        }
        // 检查是否有干预方案
        TreatmentPlan existing = this.getOne(new LambdaQueryWrapper<TreatmentPlan>()
                .select(TreatmentPlan::getId)
                .eq(TreatmentPlan::getAppointmentScheduleId, dto.getAppointmentScheduleId())
                .eq(TreatmentPlan::getInstitutionId, schedule.getInstitutionId())
                .orderByDesc(TreatmentPlan::getUpdatedAt)
                .last("LIMIT 1"));
        if (existing != null) {
            throw new BusinessException("干预方案已存在");
        }
        // 生成主方案
        TreatmentPlan plan = new TreatmentPlan();
        BeanUtil.copyProperties(dto, plan);
        plan.setPlanType(schedule.getIsFirstVisit() ? InterventionTypeEnum.INITIAL_INTERVENTION.getCode() : InterventionTypeEnum.REVISIT_ADJUSTMENT.getCode());
        plan.setPlanDate(LocalDate.now());
        plan.setDiagnosisTypes(codeListToString(dto.getDiagnosisTypes()));
        plan.setId(identifierGenerator.nextId(plan).toString());
        // 生成各个子方案
        List<TreatmentDetail> details = generateDetails(dto);
        // 主方案设置复查时间,诊断结果
        setReviewTime(plan, dto.getReviewRule(), details);
        // 构建结构化诊断结果
        StructuredInterventionVO structured = buildStructuredDiagnosis(plan, details);
        plan.setStructuredDiagnosis(JSONUtil.toJsonStr(structured));
        plan.setDiagnosis(buildTextDiagnosis(structured));
        // 设置子方案的干预方案ID及复查规则
        for (TreatmentDetail detail : details) {
            detail.setPlanId(plan.getId());
            detail.setReviewRule(plan.getReviewRule());
        }

        //设置是否配镜
        if(dto.getIsGlasses()!=null){
            Patient patient = patientService.getById(dto.getPatientId());
            patient.setIsGlasses(dto.getIsGlasses());
            patientService.updateById(patient);
        }

        // 保存至数据库
        save(plan);
        treatmentDetailService.saveBatch(details);
        applicationContext.getBean(TreatmentPlanService.class).asyncMethod(schedule, plan);
    }

    /**
     * 构建结构化诊断结果
     * @param plan 干预方案
     * @param details 子方案列表
     * @return 结构化诊断结果
     */
    private StructuredInterventionVO buildStructuredDiagnosis(TreatmentPlan plan, List<TreatmentDetail> details) {
        // 四种干预方案项目列表
        List<StructuredInterventionVO.PlanItemVO> planItems = new ArrayList<>();
        int index = 1;
        TreatmentDetail optical = findDetailByType(details, TreatmentTypeEnum.OPTICAL_INTERVENTION);
        if (optical != null) {
            List<StructuredInterventionVO.PlanItemVO> opticalItems = buildOpticalPlanItems(optical, index);
            planItems.addAll(opticalItems);
            index += opticalItems.size();
        }
        TreatmentDetail drug = findDetailByType(details, TreatmentTypeEnum.DRUG_INTERVENTION);
        if (drug != null) {
            planItems.addAll(buildDrugPlanItems(drug, index));
            index += countDrugItems(drug);
        }
        TreatmentDetail visual = findDetailByType(details, TreatmentTypeEnum.VISUAL_TRAINING);
        if (visual != null) {
            planItems.add(StructuredInterventionVO.PlanItemVO.builder()
                    .index(index++)
                    .name("视觉训练")
                    .remark(visual.getRemarks())
                    .build());
        }
        TreatmentDetail env = findDetailByType(details, TreatmentTypeEnum.ENVIRONMENTAL_INTERVENTION);
        if (env != null) {
            planItems.add(StructuredInterventionVO.PlanItemVO.builder()
                    .index(index)
                    .name("环境干预")
                    .remark(env.getRemarks() == null || env.getRemarks().isEmpty() ? buildEnvInstructions(env) : env.getRemarks())
                    .build());
        }

        return StructuredInterventionVO.builder()
                .planItems(planItems)
                .diagnosisSuggestion(buildDiagnosisSuggestion(plan.getDiagnosisTypes(), details))
                .reviewTime(plan.getReviewRule())
                .build();
    }

    /**
     * 根据类型查找子方案
     * @param details 子方案列表
     * @param type 类型
     * @return 子方案
     */
    private TreatmentDetail findDetailByType(List<TreatmentDetail> details, TreatmentTypeEnum type) {
        return details.stream()
                .filter(d -> d.getTreatmentType().equals(type.getCode()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 构建主方案项目
     * @param optical 主方案
     * @param startIndex 开始索引
     * @return 主方案项目列表
     */
    private List<StructuredInterventionVO.PlanItemVO> buildOpticalPlanItems(TreatmentDetail optical, int startIndex) {
        List<StructuredInterventionVO.PlanItemVO> items = new ArrayList<>();
        String[] parts = optical.getSpecificDetails().split("split");
        int idx = startIndex;
        for (String part : parts) {
            if (part.trim().isEmpty()) {
                continue;
            }
            // 方案名称 和 注意事项
            String[] lines = part.trim().split("\n", 2);
            items.add(StructuredInterventionVO.PlanItemVO.builder()
                    .index(idx++)
                    .name(lines[0].trim())
                    .remark(lines.length > 1 ? lines[1].trim() : "")
                    .build());
        }
        return items;
    }

    /**
     * 构建药物干预项目
     * @param drug 药物干预子方案
     * @param startIndex 开始索引
     * @return 药物干预项目列表
     */
    private List<StructuredInterventionVO.PlanItemVO> buildDrugPlanItems(TreatmentDetail drug, int startIndex) {
        List<StructuredInterventionVO.PlanItemVO> items = new ArrayList<>();
        String[] codes = drug.getTreatmentCode().split(",");
        int idx = startIndex;
        boolean atropineAdded = false;
        
        for (String code : codes) {
            if (code.trim().isEmpty()) {
                continue;
            }
            int codeInt = Integer.parseInt(code.trim());
            String name = TreatmentCodeEnum.getNameByCode(codeInt);
            if (name == null) {
                continue;
            }

            if (codeInt == TreatmentCodeEnum.DIBUTAMINE_MIST.getCode()) {
                items.add(StructuredInterventionVO.PlanItemVO.builder()
                        .index(idx++)
                        .name(name)
                        .remark(TreatmentCodeEnum.DefaultRemark.DIBUTAMINE_MIST)
                        .build());
            } else if (!atropineAdded) {
                items.add(StructuredInterventionVO.PlanItemVO.builder()
                        .index(idx++)
                        .name("低浓度阿托品")
                        .remark(drug.getRemarks())
                        .build());
                atropineAdded = true;
            }
        }
        return items;
    }

    /**
     * 计算药物干预项目数量
     * @param drug 药物干预子方案
     * @return 药物干预项目数量
     */
    private int countDrugItems(TreatmentDetail drug) {
        String[] codes = drug.getTreatmentCode().split(",");
        boolean hasAtropine = false, hasDibutamine = false;
        for (String code : codes) {
            if (code.trim().isEmpty()) {
                continue;
            }
            int codeInt = Integer.parseInt(code.trim());
            if (codeInt == TreatmentCodeEnum.DIBUTAMINE_MIST.getCode()) {
                hasDibutamine = true;
            } else {
                hasAtropine = true;
            }
        }
        return (hasAtropine ? 1 : 0) + (hasDibutamine ? 1 : 0);
    }

    /**
     * 构建环境干预项目
     * @param env 环境干预子方案
     * @return 环境干预项目
     */
    private String buildEnvInstructions(TreatmentDetail env) {
        return Arrays.stream(env.getTreatmentCode().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(code -> TreatmentCodeEnum.getNameByCode(Integer.parseInt(code)))
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n"));
    }

    /**
     * 构建结构化诊断建议
     * @param diagnosisTypes 诊断类型
     * @param details 子方案列表
     * @return 结构化诊断建议
     */
    private StructuredInterventionVO.DiagnosisSuggestionVO buildDiagnosisSuggestion(String diagnosisTypes, List<TreatmentDetail> details) {
        // 诊断结果（近视、远视等）
        List<String> typeList = Arrays.stream(diagnosisTypes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(code -> {
                    try {
                        return DiagnosisType.getDescriptionByCode(Integer.parseInt(code));
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return StructuredInterventionVO.DiagnosisSuggestionVO.builder()
                .diagnosisTypes(typeList)
                .opticalIntervention(buildOpticalSuggestion(details))
                .drugIntervention(buildDrugSuggestion(details))
                .visualTraining(buildVisualSuggestion(details))
                .environmentalIntervention(buildEnvSuggestion(details))
                .build();
    }

    /**
     * 构建光学干预方案建议
     * @param details 子方案列表
     * @return 方案建议
     */
    private StructuredInterventionVO.OpticalInterventionVO buildOpticalSuggestion(List<TreatmentDetail> details) {
        TreatmentDetail optical = findDetailByType(details, TreatmentTypeEnum.OPTICAL_INTERVENTION);
        if (optical == null) {
            return StructuredInterventionVO.OpticalInterventionVO.builder().enabled(false).build();
        }
        List<String> frameGlasses = new ArrayList<>();
        // 接触镜的StringBuilder
        List<String> contactLenses = new ArrayList<>();
        // 控制型镜片的StringBuilder
        List<String> controlLenses = new ArrayList<>();
        for (String code : optical.getTreatmentCode().split(",")) {
            if (code.trim().isEmpty()) {
                continue;
            }
            TreatmentCodeEnum item = TreatmentCodeEnum.getEnumByCode(Integer.parseInt(code.trim()));
            if (item == null) {
                continue;
            }
            String name = item.getName();
            if (name.contains("--")) {
                String subName = name.split("--", 2)[1];
                if (Boolean.TRUE.equals(item.getIsContactLens())) {
                    contactLenses.add(subName);
                } else {
                    controlLenses.add(subName);
                }
            } else {
                frameGlasses.add(name);
            }
        }
        return StructuredInterventionVO.OpticalInterventionVO.builder()
                .enabled(true)
                .frameGlasses(frameGlasses)
                .contactLenses(contactLenses)
                .controlLenses(controlLenses)
                .build();
    }

    /**
     * 构建药物干预建议
     * @param details 子方案列表
     * @return 药物干预建议
     */
    private StructuredInterventionVO.DrugInterventionVO buildDrugSuggestion(List<TreatmentDetail> details) {
        TreatmentDetail drug = findDetailByType(details, TreatmentTypeEnum.DRUG_INTERVENTION);
        if (drug == null) {
            return StructuredInterventionVO.DrugInterventionVO.builder().enabled(false).build();
        }
        List<StructuredInterventionVO.DrugItemVO> drugs = new ArrayList<>();
        for (String code : drug.getTreatmentCode().split(",")) {
            if (code.trim().isEmpty()) {
                continue;
            }
            int codeInt = Integer.parseInt(code.trim());
            String name = TreatmentCodeEnum.getNameByCode(codeInt);
            if (name == null) {
                continue;
            }
            drugs.add(StructuredInterventionVO.DrugItemVO.builder().name(name).build());
        }

        return StructuredInterventionVO.DrugInterventionVO.builder().enabled(true).drugs(drugs).build();
    }

    /**
     * 构建视觉训练建议
     * @param details 子方案列表
     * @return 视觉训练建议
     */
    private StructuredInterventionVO.VisualTrainingVO buildVisualSuggestion(List<TreatmentDetail> details) {
        TreatmentDetail visual = findDetailByType(details, TreatmentTypeEnum.VISUAL_TRAINING);
        if (visual == null) {
            return StructuredInterventionVO.VisualTrainingVO.builder().enabled(false).build();
        }
        List<String> items = Arrays.stream(visual.getTreatmentCode().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(code -> TreatmentCodeEnum.getNameByCode(Integer.parseInt(code)))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return StructuredInterventionVO.VisualTrainingVO.builder()
                .enabled(true)
                .trainingItems(items)
                .build();
    }

    /**
     * 构建环境干预建议
     * @param details 子方案列表
     * @return 环境干预建议
     */
    private StructuredInterventionVO.EnvironmentalInterventionVO buildEnvSuggestion(List<TreatmentDetail> details) {
        TreatmentDetail env = findDetailByType(details, TreatmentTypeEnum.ENVIRONMENTAL_INTERVENTION);
        if (env == null) {
            return StructuredInterventionVO.EnvironmentalInterventionVO.builder().enabled(false).build();
        }
        List<String> items = new ArrayList<>();
        if (env.getRemarks() != null && !env.getRemarks().isEmpty()) {
            // 使用医生填写的信息
            items.add(env.getRemarks());
        } else {
            // 使用默认环境干预项目
            items = Arrays.stream(env.getTreatmentCode().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(code -> TreatmentCodeEnum.getNameByCode(Integer.parseInt(code)))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return StructuredInterventionVO.EnvironmentalInterventionVO.builder().enabled(true).items(items).build();
    }

    /**
     * 构建文本诊断
     * @param structured 结构化数据
     * @return 文本诊断
     */
    private String buildTextDiagnosis(StructuredInterventionVO structured) {
        StringBuilder sb = new StringBuilder("一、方案\n");
        for (StructuredInterventionVO.PlanItemVO item : structured.getPlanItems()) {
            sb.append(item.getIndex()).append(".").append(item.getName()).append("\n");
            if (item.getRemark() != null && !item.getRemark().isEmpty()) {
                sb.append(item.getRemark()).append("\n");
            }
        }

        sb.append("\n\n二、诊断及建议:\n");
        sb.append(String.join(",", structured.getDiagnosisSuggestion().getDiagnosisTypes())).append("\n\n");

        StructuredInterventionVO.DiagnosisSuggestionVO suggestion = structured.getDiagnosisSuggestion();
        
        if (suggestion.getOpticalIntervention() != null && Boolean.TRUE.equals(suggestion.getOpticalIntervention().getEnabled())) {
            sb.append("光学干预:\n");
            StructuredInterventionVO.OpticalInterventionVO optical = suggestion.getOpticalIntervention();
            optical.getFrameGlasses().forEach(g -> sb.append("    ").append(g).append("\n"));
            if (!optical.getContactLenses().isEmpty()) {
                sb.append("    接触镜--").append(String.join("、", optical.getContactLenses())).append("\n");
            }
            if (!optical.getControlLenses().isEmpty()) {
                sb.append("    青少年控制型镜片--").append(String.join("、", optical.getControlLenses())).append("\n");
            }
        }

        if (suggestion.getDrugIntervention() != null && Boolean.TRUE.equals(suggestion.getDrugIntervention().getEnabled())) {
            sb.append("药物干预:\n");
            suggestion.getDrugIntervention().getDrugs().forEach(d -> sb.append("    ").append(d.getName()).append("\n"));
        }

        if (suggestion.getVisualTraining() != null && Boolean.TRUE.equals(suggestion.getVisualTraining().getEnabled())) {
            sb.append("视觉训练:\n");
            suggestion.getVisualTraining().getTrainingItems().forEach(t -> sb.append("    ").append(t).append(" "));
        }

        if (suggestion.getEnvironmentalIntervention() != null && Boolean.TRUE.equals(suggestion.getEnvironmentalIntervention().getEnabled())) {
            sb.append("\n环境干预:\n");
            suggestion.getEnvironmentalIntervention().getItems().forEach(e -> sb.append("    ").append(e).append("\n"));
        }

        sb.append("\n三、复查时间:\n ").append(structured.getReviewTime());
        return sb.toString();
    }

    /**
     * 设置复查时间
     * @param plan 治疗方案
     * @param reviewRule 复查规则
     * @param details 子方案列表
     */
    private void setReviewTime(TreatmentPlan plan, Object reviewRule, List<TreatmentDetail> details) {
        String rule = null;
        if (reviewRule == null) {
            // 使用默认时间
            for (TreatmentDetail detail : details) {
                if (rule != null && !rule.equals(TreatmentCodeEnum.DefaultReviewRule.NULL.getMessage())) {
                    break;
                }
                if (detail.getReviewRule() != null && !detail.getReviewRule().isBlank()) {
                    rule = detail.getReviewRule();
                }
            }
        } else {
            // 判断reviewRule是字符串还是整数类型
            try {
                int code = Integer.parseInt(reviewRule.toString());
                rule = TreatmentCodeEnum.DefaultReviewRule.getMessageByCode(code);
//                if (rule == null) {
//                    rule = "每3个月";
//                }
            } catch (NumberFormatException e) {
                rule = reviewRule.toString();
            }
        }
        plan.setReviewRule(rule);
        // 解析带时间的字符串，获得下次复查时间
        List<LocalDate> dates = TimeUtil.parseRuleString(rule, plan.getPlanDate());
        plan.setNextReviewDate(TimeUtil.getNextReviewDate(dates));
    }

    /**
     * 生成子方案
     * @param dto 生成参数
     * @return 子方案列表
     */
    private List<TreatmentDetail> generateDetails(InterventionGenerateDTO dto) {
        List<TreatmentDetail> details = new ArrayList<>();
        // 按方案类型分类
        for (InterventionDetailDTO detailDTO : dto.getDetailList()) {
            TreatmentTypeEnum type = TreatmentTypeEnum.fromCode(detailDTO.getType());
            if (type == null) {
                throw new BusinessException("干预方案代码不存在");
            }
            // 检查该集合代码是否是同一类型
            if (!TreatmentCodeEnum.isSameType(detailDTO.getTypeCode(), type)) {
                throw new BusinessException("干预方案代码类型错误");
            }
            TreatmentDetail detail = switch (type) {
                case OPTICAL_INTERVENTION -> generateOpticalDetail(detailDTO);
                case DRUG_INTERVENTION -> generateDrugDetail(detailDTO);
                case VISUAL_TRAINING -> generateVisualTrainingDetail(detailDTO);
                case ENVIRONMENTAL_INTERVENTION -> generateEnvironmentalDetail(detailDTO);
            };
            details.add(detail);
        }
        return details;
    }

    /**
     * 生成光学干预子方案
     * @param dto 生成参数
     * @return 光学干预子方案
     */
    private TreatmentDetail generateOpticalDetail(InterventionDetailDTO dto) {
        List<Integer> typeCode = dto.getTypeCode();
        if (opticalValidate(typeCode)) {
            throw new BusinessException("不能同时设置近视和非近视类型眼镜");
        }
        TreatmentDetail detail = TreatmentDetail.builder()
                .treatmentType(dto.getType())
                .treatmentCode(codeListToString(typeCode))
                .build();
        // 默认复查时间(有多种眼镜时，优先级 ok镜 > 离焦RGP,离焦软镜,巩膜镜 > 其他 )
        detail.setReviewRule(setDefaultReviewRule(typeCode));
        // 注意事项
        detail.setRemarks(setDefaultRemark(typeCode, dto.getRemark()));
        detail.setSpecificDetails(detail.getRemarks());
        return detail;
    }

    /**
     * 生成药物干预子方案
     * @param dto 生成参数
     * @return 药物干预子方案
     */
    private TreatmentDetail generateDrugDetail(InterventionDetailDTO dto) {
        List<Integer> typeCode = dto.getTypeCode();
        TreatmentDetail detail = TreatmentDetail.builder()
                .treatmentType(dto.getType())
                .treatmentCode(codeListToString(typeCode))
                .reviewRule(TreatmentCodeEnum.DefaultReviewRule.NULL.getMessage())
                .build();
        if (dto.getRemark() != null && !dto.getRemark().isBlank()) {
            detail.setRemarks(dto.getRemark());
        } else {
            boolean hasDibutamine = typeCode.stream().allMatch(c -> c.equals(TreatmentCodeEnum.DIBUTAMINE_MIST.getCode()));
            detail.setRemarks(hasDibutamine ? TreatmentCodeEnum.DefaultRemark.DIBUTAMINE_MIST : TreatmentCodeEnum.DefaultRemark.LOW_CONCENTRATION_ATROPINE_DROP);
        }
        detail.setSpecificDetails(generateDrugSpecificDetails(detail));
        return detail;
    }

    /**
     * 生成药物干预具体详情
     * @param detail 子方案
     * @return 具体详情
     */
    private String generateDrugSpecificDetails(TreatmentDetail detail) {
        StringBuilder sb = new StringBuilder();
        // 低浓度阿托品和地巴唑雾化可同时使用
        boolean atropineExists = false;
        for (String code : detail.getTreatmentCode().split(",")) {
            if (code.trim().startsWith("125")) {
                // 地巴唑雾化(前后用'split'分割)
                sb.append("split").append(TreatmentCodeEnum.getNameByCode(code.trim())).append("\nsplit");
            } else if (!atropineExists) {
                String name = TreatmentCodeEnum.getNameByCode(code.trim());
                // 低浓度阿托品
                if (name != null && name.length() >= 6) {
                    sb.append(name, 0, 6).append("\n").append(detail.getRemarks()).append("\n");
                    atropineExists = true;
                }
            }
        }
        return sb.toString();
    }

    /**
     * 生成视觉训练子方案
     * @param dto 生成参数
     * @return 视觉训练子方案
     */
    private TreatmentDetail generateVisualTrainingDetail(InterventionDetailDTO dto) {
        TreatmentDetail detail = TreatmentDetail.builder()
                .treatmentType(dto.getType())
                .treatmentCode(codeListToString(dto.getTypeCode()))
                .reviewRule(TreatmentCodeEnum.DefaultReviewRule.NULL.getMessage())
                .remarks(dto.getRemark() != null && !dto.getRemark().isBlank() ? dto.getRemark() : TreatmentCodeEnum.DefaultRemark.VISUAL_TRAINING)
                .build();
        detail.setSpecificDetails(TreatmentTypeEnum.VISUAL_TRAINING.getDescription() + "\n" + detail.getRemarks() + "\n");
        return detail;
    }

    /**
     * 生成环境干预子方案
     * @param dto 生成参数
     * @return 环境干预子方案
     */
    private TreatmentDetail generateEnvironmentalDetail(InterventionDetailDTO dto) {
        TreatmentDetail detail = TreatmentDetail.builder()
                .treatmentType(dto.getType())
                .treatmentCode(codeListToString(dto.getTypeCode()))
                .reviewRule(TreatmentCodeEnum.DefaultReviewRule.NULL.getMessage())
                .remarks(dto.getRemark() != null && !dto.getRemark().isBlank() ? dto.getRemark() : TreatmentCodeEnum.DefaultRemark.ENVIRONMENTAL_INTERVENTION)
                .build();
        detail.setSpecificDetails(TreatmentTypeEnum.ENVIRONMENTAL_INTERVENTION.getDescription());
        return detail;
    }

    /**
     * 设置默认备注
     * @param typeCode 类型代码
     * @param remark 备注
     * @return 备注
     */
    private String setDefaultRemark(List<Integer> typeCode, String remark) {
        boolean hasContactLens = false, hasFrameGlasses = false;
        boolean hasCustomRemark = remark != null && !remark.isEmpty();
        
        for (Integer code : typeCode) {
            TreatmentCodeEnum item = TreatmentCodeEnum.getEnumByCode(code);
            if (item != null && Boolean.TRUE.equals(item.getIsContactLens())) {
                hasContactLens = true;
            } else {
                hasFrameGlasses = true;
            }
        }
        // 默认注意事项(两者同时有时，规定框架眼镜在上面, 中间以"split"分隔)
        StringBuilder sb = new StringBuilder();
        if (hasFrameGlasses) {
            sb.append("框架眼镜\n");
            // 拼接医生自定义注意事项
            sb.append(hasCustomRemark ? remark : TreatmentCodeEnum.DefaultRemark.FRAME_GLASSES).append("\n");
        }
        if (hasContactLens && hasFrameGlasses) {
            sb.append("split");
        }
        if (hasContactLens) {
            sb.append("角膜接触镜\n");
            sb.append(hasCustomRemark ? remark : TreatmentCodeEnum.DefaultRemark.CORNEAL_CONTACT_LENS).append("\n");
        }
        return sb.toString();
    }

    /**
     * 设置默认复查规则
     * @param typeCode 类型代码
     * @return 复查规则
     */
    private String setDefaultReviewRule(List<Integer> typeCode) {
        int level = 1;
        for (Integer code : typeCode) {
            if (code.equals(TreatmentCodeEnum.OK_LENS.getCode())) {
                level = 3;
                break;
            } else if (code.equals(TreatmentCodeEnum.DISFOCUS_RGP.getCode())
                    || code.equals(TreatmentCodeEnum.DISFOCUS_SOFT_LENS.getCode())
                    || code.equals(TreatmentCodeEnum.CORNEAL_MOLD.getCode())) {
                level = 2;
            }
        }
        return switch (level) {
            case 3 -> TreatmentCodeEnum.DefaultReviewRule.OK_LENS.getMessage();
            case 2 -> TreatmentCodeEnum.DefaultReviewRule.DISFOCUS_RGP.getMessage();
            default -> TreatmentCodeEnum.DefaultReviewRule.FRAME_GLASSES.getMessage();
        };
    }

    /**
     * 光学干预类型校验
     * @param typeCode 类型代码
     * @return 是否同时存在近视和非近视类型眼镜
     */
    private boolean opticalValidate(List<Integer> typeCode) {
        int myopia = 0, nonMyopia = 0;
        for (Integer code : typeCode) {
            TreatmentCodeEnum item = TreatmentCodeEnum.getEnumByCode(code);
            if (item != null && Boolean.TRUE.equals(item.getIsMyopiaGlasses())) {
                myopia = 1;
            } else {
                nonMyopia = 1;
            }
        }
        return (myopia & nonMyopia) == 1;
    }

    @Override
    public InterventionVO queryInterventionPlanById(String id) {
        TreatmentPlan treatmentPlan = redisService.get(TreatmentPlanPrefix.treatmentPlan, id, TreatmentPlan.class);
        if (treatmentPlan == null) {
            treatmentPlan = this.getById(id);
            if (treatmentPlan == null) {
                return null;
            }
            redisService.set(TreatmentPlanPrefix.treatmentPlan, id, treatmentPlan);
        }
        return ObjectConvertUtil.treatmentPlanToVO(treatmentPlan, hospitalInfoService.getInfo(treatmentPlan.getInstitutionId()).getName());
    }

    /**
     * 异步执行
     */
    @Async("taskExecutor")
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void asyncMethod(AppointmentSchedule appointmentSchedule, TreatmentPlan treatmentPlan) {
        // 生成新方案时，之前的旧方案复查时间设为null
        this.update(new LambdaUpdateWrapper<TreatmentPlan>()
                .eq(TreatmentPlan::getPatientId, treatmentPlan.getPatientId())
                .eq(TreatmentPlan::getInstitutionId, treatmentPlan.getInstitutionId())
                .ne(TreatmentPlan::getId, treatmentPlan.getId())
                .set(TreatmentPlan::getNextReviewDate, null));
        // 刷新缓存
        redisService.delete(HospitalRecordPrefix.interventionDetailMonthly, appointmentSchedule.getInstitutionId());
        redisService.delete(TreatmentPlanPrefix.getHistoryList, treatmentPlan.getPatientId());
        redisService.delete(TreatmentPlanPrefix.latestTreatmentPlan, treatmentPlan.getPatientId());
        redisService.set(TreatmentPlanPrefix.treatmentPlan, treatmentPlan.getPatientId() + ":" + appointmentSchedule.getId(), treatmentPlan);
        redisService.incr(HospitalRecordPrefix.interventionCountMonthly, appointmentSchedule.getInstitutionId());
    }

    private String codeListToString(List<Integer> list) {
        return list.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}