package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.vo.AxialLengthDataPointVO;
import com.swpu.myopia_management.service.GrowthRecordService;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.GrowthRecordPrefix;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 眼轴记录控制器
 * 提供眼轴记录折线图数据查询功能
 */
@RestController
@RequestMapping("/growth-record")
@Slf4j
@Tag(name = "眼轴记录", description = "眼轴记录折线图数据查询")
public class GrowthRecordController {

    @Resource
  private GrowthRecordService growthRecordService;
    
    @Resource
    private RedisService redisService;

    /**
     * 获取患者眼轴记录折线图数据
     */
    @GetMapping("/axial-length-chart/{patientId}")
    @Operation(summary = "查询眼轴记录折线图数据", description = "根据患者 ID 查询眼轴记录折线图数据点列表")
    @SaCheckRole(value = {UserType.DOCTOR,UserType.PARENT}, mode = SaMode.OR)
    public Result<List<AxialLengthDataPointVO>> getAxialLengthChartData(
            @Parameter(description = "患者 ID") @PathVariable String patientId) {
        try {
            // 先尝试从缓存获取
            List<AxialLengthDataPointVO> cachedResult = redisService.getList(
                GrowthRecordPrefix.AXIAL_LENGTH_CHART, 
                patientId, 
                AxialLengthDataPointVO.class
            );
            if (cachedResult != null) {
                log.info("从缓存中获取眼轴记录图表数据：{}", patientId);
                return Result.success(cachedResult);
            }
            
            List<AxialLengthDataPointVO> chartData = growthRecordService.getAxialLengthChartData(patientId);
            
            // 存入缓存
            redisService.setList(GrowthRecordPrefix.AXIAL_LENGTH_CHART, patientId, chartData);
            log.info("眼轴记录图表数据已存入缓存：{}", patientId);
            
            return Result.success(chartData);
        } catch (Exception e) {
            log.error("获取眼轴记录折线图数据失败，patientId: {}", patientId, e);
            return Result.error("获取眼轴记录数据失败：" + e.getMessage());
        }
    }
}
