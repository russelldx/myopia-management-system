package com.swpu.myopia_management.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.mapper.TreatmentPlanMapper;
import com.swpu.myopia_management.model.entity.TreatmentPlan;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.ReviewReminderPrefix;
import com.swpu.myopia_management.service.MessageService;
import com.swpu.myopia_management.util.TimeUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * ReviewReminderTask
 * 定时任务：复查提醒
 * @author russell
 * @date 2026/2/27
 */
@Component
@Slf4j
public class ReviewReminderTask {
    @Resource
    private TreatmentPlanMapper treatmentPlanMapper;

    @Resource
    private ApplicationContext applicationContext;

    @Resource
    private MessageService messageService;

    @Resource
    private RedisService redisService;

    /**
     * 每天检查缓存中的今日复查患者
     * 每天凌晨5点执行
     */
    @Scheduled(cron = "0 0 5 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void checkReviewDate() {
        log.info("检查今日复查患者");
        Set<String> patientIds = redisService.sMembers(ReviewReminderPrefix.REVIEW_REMINDER, LocalDate.now().toString(), String.class);
        if (patientIds == null || patientIds.isEmpty()) {
            log.info("今日无需要复查的患者");
            return;
        }
        log.info("今日需要复查的患者数：{}", patientIds.size());
        log.info("今日需要复查的患者：{}", patientIds.toArray());
        for (String patientId : patientIds) {
            // 发送通知
            messageService.sendNotification(null, patientId, MessageEnum.REMIND_REVIEW);
            // 异步更新干预方案的复查日期
            applicationContext.getBean(ReviewReminderTask.class).updateReviewDate(patientId);
            // 删除缓存
            redisService.sRemove(ReviewReminderPrefix.REVIEW_REMINDER, LocalDate.now().toString(), patientId);
        }

    }

    /**
     * 同步未来七天需要复查的患者到缓存
     * 每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void syncReviewPatientsToCache() {
        log.info("同步未来七天需要复查的患者到缓存");
        int count = 0;
        List<TreatmentPlan> treatmentPlans = treatmentPlanMapper.selectList(new LambdaQueryWrapper<TreatmentPlan>()
                .select(TreatmentPlan::getPatientId, TreatmentPlan::getNextReviewDate)
                .ge(TreatmentPlan::getNextReviewDate, LocalDate.now().toString())
                .le(TreatmentPlan::getNextReviewDate, LocalDate.now().plusDays(7).toString()));
        for (TreatmentPlan treatmentPlan : treatmentPlans) {
            redisService.sAdd(ReviewReminderPrefix.REVIEW_REMINDER, treatmentPlan.getNextReviewDate().toString(), treatmentPlan.getPatientId());
            count++;
        }
        log.info("共同步{}条", count);
    }

    /**
     * 更新复查日期
     */
    @Async("taskExecutor")
    @Transactional
    public void updateReviewDate(String patientId) {
        log.info("更新患者{}复查日期", patientId);
        List<TreatmentPlan> treatmentPlans = treatmentPlanMapper.selectList(new LambdaQueryWrapper<TreatmentPlan>()
                        .eq(TreatmentPlan::getPatientId, patientId)
                        .eq(TreatmentPlan::getNextReviewDate, LocalDate.now()));
        for (TreatmentPlan treatmentPlan : treatmentPlans) {
            String reviewRule = treatmentPlan.getReviewRule();
            LocalDate planDate = treatmentPlan.getPlanDate();
            LocalDate nextReviewDate;
            // 自动判断规则类型：指定日期格式返回null，周期规则计算下次日期
            if (TimeUtil.isAbsoluteDateRule(reviewRule)) {
                nextReviewDate = null;
            } else {
                nextReviewDate = TimeUtil.getNextReviewDate(
                        TimeUtil.parseRuleString(reviewRule, planDate));
            }
            int u = treatmentPlanMapper.update(new LambdaUpdateWrapper<TreatmentPlan>()
                    .eq(TreatmentPlan::getId, treatmentPlan.getId())
                    .set(TreatmentPlan::getNextReviewDate, nextReviewDate));
            if (u > 0) {
                log.info("更新患者{}复查日期成功，下次复查日期：{}", patientId, nextReviewDate);
            } else {
                log.info("更新患者{}复查日期失败", patientId);
            }
        }
    }
}
