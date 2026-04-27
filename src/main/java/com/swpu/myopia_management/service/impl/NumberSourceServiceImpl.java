package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.common.ResultCode;
import com.swpu.myopia_management.constant.TimeSlotEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.ScheduleReleaseMapper;
import com.swpu.myopia_management.model.dto.NumberSourceAddRequestDTO;
import com.swpu.myopia_management.model.dto.NumberSourceBatchDeleteDTO;
import com.swpu.myopia_management.model.dto.NumberSourceDeleteDTO;
import com.swpu.myopia_management.model.dto.NumberSourceListRequestDTO;
import com.swpu.myopia_management.model.entity.ScheduleRelease;
import com.swpu.myopia_management.model.vo.NumberSourceVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.AvailableAppointmentSlotKey;
import com.swpu.myopia_management.service.NumberSourceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * NumberSourceServiceImpl
 *
 * @author russell
 * @date 2026/1/28
 */
@Service
@Slf4j
public class NumberSourceServiceImpl extends ServiceImpl<ScheduleReleaseMapper, ScheduleRelease> implements NumberSourceService {
    @Resource
    private ScheduleReleaseMapper scheduleReleaseMapper;

    @Resource
    private RedisService redisService;

    /**
     * 添加号源
     *
     * @param numberSourceAddRequestDTO 号源添加请求DTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addNumberSource(NumberSourceAddRequestDTO numberSourceAddRequestDTO) {
        LocalDate date = numberSourceAddRequestDTO.getReleaseDate();
        TimeSlotEnum timeSlot = TimeSlotEnum.fromCode(numberSourceAddRequestDTO.getTimeSlot());
        // 检查发布时间是否早于当前时间
        LocalDateTime now = LocalDateTime.now();
        String[] timeParts = timeSlot.getStartTime().split(":");
        LocalDateTime releaseTime = date.atTime(Integer.parseInt(timeParts[0]), Integer.parseInt(timeParts[1]));
        if (now.isAfter(releaseTime)) {
            throw new BusinessException("禁止操作过去的号源");
        }
        // 判断号源数量是否合法
        Integer count = numberSourceAddRequestDTO.getMaxSlots();
        if (count == null || count <= 0) {
            throw new BusinessException("号源数量必须大于0");
        }
        // 查询数据库是否有当前时间段的记录
        ScheduleRelease scheduleRelease = scheduleReleaseMapper.selectOne(new LambdaQueryWrapper<ScheduleRelease>()
                .eq(ScheduleRelease::getInstitutionId, numberSourceAddRequestDTO.getInstitutionId())
                .eq(ScheduleRelease::getReleaseDate, date)
                .eq(ScheduleRelease::getTimeSlot, numberSourceAddRequestDTO.getTimeSlot()));
        ScheduleRelease add = new ScheduleRelease();
        if (scheduleRelease == null) {
            // 正常添加
            addDirectly(numberSourceAddRequestDTO, add);
        } else {
            // 否则, 进行号源修改
            // 有人预约过，禁止操作
            Integer availableSlots = scheduleRelease.getAvailableSlots();
            Integer maxSlots = scheduleRelease.getMaxSlots();
            if (availableSlots < maxSlots) {
                throw new BusinessException("该时间段号源已被预约，无法修改");
            }
            // 覆盖号源
            int isDeleted = scheduleReleaseMapper.deleteById(scheduleRelease.getId());
            if (isDeleted <= 0) {
                throw new BusinessException("更新号源失败");
            }
            addDirectly(numberSourceAddRequestDTO, add);
        }
    }

    /**
     * 查询号源列表
     *
     * @param numberSourceListRequestDTO 号源查询请求DTO
     * @return 号源列表
     */
    @Override
    public List<NumberSourceVO> list(NumberSourceListRequestDTO numberSourceListRequestDTO) {
        List<ScheduleRelease> list = this.list(new LambdaQueryWrapper<ScheduleRelease>()
                .eq(ScheduleRelease::getInstitutionId, numberSourceListRequestDTO.getInstitutionId())
                .eq(ScheduleRelease::getReleaseDate, numberSourceListRequestDTO.getDate())
                .orderByAsc(ScheduleRelease::getTimeSlot));
        return BeanUtil.copyToList(list, NumberSourceVO.class);
    }

    /**
     * 删除号源
     *
     * @param numberSourceDeleteDTO 号源删除DTO
     */
    @Override
    public void deleteNumberSource(NumberSourceDeleteDTO numberSourceDeleteDTO) {
        ScheduleRelease scheduleRelease = scheduleReleaseMapper.selectOne(new LambdaQueryWrapper<ScheduleRelease>()
                .eq(ScheduleRelease::getInstitutionId, numberSourceDeleteDTO.getInstitutionId())
                .eq(ScheduleRelease::getReleaseDate, numberSourceDeleteDTO.getReleaseDate())
                .eq(ScheduleRelease::getTimeSlot, numberSourceDeleteDTO.getTimeSlot()));
        if (scheduleRelease == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "该时间段未发布号源");
        }
        if (scheduleRelease.getAvailableSlots() < scheduleRelease.getMaxSlots()) {
            throw new BusinessException("该时间段号源已被预约，无法删除");
        }
        this.remove(new LambdaQueryWrapper<ScheduleRelease>()
                .eq(ScheduleRelease::getInstitutionId, numberSourceDeleteDTO.getInstitutionId())
                .eq(ScheduleRelease::getReleaseDate, numberSourceDeleteDTO.getReleaseDate())
                .eq(ScheduleRelease::getTimeSlot, numberSourceDeleteDTO.getTimeSlot()));
        redisService.delete(AvailableAppointmentSlotKey.get,
                numberSourceDeleteDTO.getInstitutionId() + ":" +
                        numberSourceDeleteDTO.getReleaseDate());
    }

    /**
     * 批量删除号源
     * @param batchDeleteDTO 批量删除DTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatchByIds(NumberSourceBatchDeleteDTO batchDeleteDTO) {
        List<String> ids = batchDeleteDTO.getIds();
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("号源ID列表不能为空");
        }
        List<ScheduleRelease> scheduleReleases = this.listByIds(ids);
        if (scheduleReleases.size() != ids.size()) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "部分号源不存在");
        }
        // 校验号源是否已被预约
        for (ScheduleRelease scheduleRelease : scheduleReleases) {
            if (scheduleRelease.getAvailableSlots() < scheduleRelease.getMaxSlots()) {
                throw new BusinessException(
                    String.format("号源 %s (%s %s) 已被预约，无法删除",
                        scheduleRelease.getId(),
                        scheduleRelease.getReleaseDate(),
                        TimeSlotEnum.fromCode(scheduleRelease.getTimeSlot()).getDescription())
                );
            }
        }
        boolean removed = this.removeByIds(ids);
        if (!removed) {
            throw new BusinessException("批量删除号源失败");
        }
        scheduleReleases.stream()
            .map(sr -> sr.getInstitutionId() + ":" + sr.getReleaseDate())
            .distinct()
            .forEach(cacheKey -> redisService.delete(AvailableAppointmentSlotKey.get, cacheKey));
        log.info("批量删除号源成功，共删除 {} 条", ids.size());
    }

    /**
     * 直接添加号源
     *
     * @param numberSourceAddRequestDTO 号源添加请求DTO
     * @param add                       号源实体
     */
    private void addDirectly(NumberSourceAddRequestDTO numberSourceAddRequestDTO, ScheduleRelease add) {
        BeanUtil.copyProperties(numberSourceAddRequestDTO, add);
        add.setAvailableSlots(numberSourceAddRequestDTO.getMaxSlots());
        int insert = scheduleReleaseMapper.insert(add);
        if (insert <= 0) {
            throw new BusinessException("发布号源失败");
        }
        // 删除当天缓存
        redisService.delete(AvailableAppointmentSlotKey.get,
                numberSourceAddRequestDTO.getInstitutionId() + ":" +
                        numberSourceAddRequestDTO.getReleaseDate());
    }
}
