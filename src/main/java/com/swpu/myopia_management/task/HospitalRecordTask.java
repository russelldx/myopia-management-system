package com.swpu.myopia_management.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.swpu.myopia_management.mapper.InstitutionMapper;
import com.swpu.myopia_management.mapper.ScheduleReleaseMapper;
import com.swpu.myopia_management.service.ReservationService;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.entity.ScheduleRelease;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.HospitalRecordPrefix;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * HospitalRecordTask
 * 医院记录有关的定时任务
 *
 * @author russell
 * @date 2026/2/11
 */
@Component
@Slf4j
public class HospitalRecordTask {

    @Resource
    private RedisService redisService;

    @Resource
    private InstitutionMapper institutionMapper;

    @Resource
    private ScheduleReleaseMapper scheduleReleaseMapper;

    @Resource
    private ReservationService reservationService;

    /**
     * 每日重置今日挂号量缓存
     * 每天凌晨1点执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void resetTodayAppointmentCountCache() {
        log.info("线程{}重置今日挂号量缓存", Thread.currentThread().getName());
        List<Institution> list = getInstitutions();
        for (Institution institution : list) {
            redisService.set(HospitalRecordPrefix.appointmentScheduleCountToday, institution.getId(), 0);
        }
    }

    /**
     * 每月重置月度干预方案数
     * 每月1日凌晨0点执行
     */
    @Scheduled(cron = "0 0 0 1 * ?")
    public void resetMonthlyInterventionPlanCount() {
        log.info("线程{}重置月度干预方案数", Thread.currentThread().getName());
        List<Institution> list = getInstitutions();
        for (Institution institution : list) {
            redisService.set(HospitalRecordPrefix.interventionCountMonthly, institution.getId(), 0);
        }
    }

    /**
     * 每日修改号源状态
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void resetAppointmentSourceStatus() {
        log.info("线程{}修改号源状态", Thread.currentThread().getName());
        scheduleReleaseMapper.update(new LambdaUpdateWrapper<ScheduleRelease>()
                .eq(ScheduleRelease::getIsActive, 1)
                .lt(ScheduleRelease::getReleaseDate, LocalDate.now())
                .set(ScheduleRelease::getIsActive, 0));
    }

    /**
     * 自动完成过期预约记录
     * 每日晚上11点执行一次
     */
    @Scheduled(cron = "0 0 23 * * ?")
    public void autoCompleteExpiredAppointments() {
        log.info("线程{}开始处理过期预约记录", Thread.currentThread().getName());
        reservationService.autoCompleteExpiredAppointments();
    }

    /**
     * 更新预约记录为已就诊
     * 每天0点15分执行
     */
    @Scheduled(cron = "0 15 0 * * ?")
    public void updateAppointmentRecordsToVisited() {
        log.info("线程{}更新预约记录为已就诊", Thread.currentThread().getName());
        reservationService.updateAppointmentRecordsToVisited();
    }

    /**
     * 获取所有医院的id
     */
    private List<Institution> getInstitutions() {
        return institutionMapper.selectList(new LambdaQueryWrapper<Institution>()
                .eq(Institution::getStatus, "正常")
                .select(Institution::getId));
    }

}
