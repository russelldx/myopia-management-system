package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.common.ResultCode;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.DoctorAddReservationByUserIdRequestDTO;
import com.swpu.myopia_management.model.dto.DoctorAddReservationRequestDTO;
import com.swpu.myopia_management.model.dto.ReservableNumberRequestDTO;
import com.swpu.myopia_management.model.dto.ReservationRequestDTO;
import com.swpu.myopia_management.model.vo.AppointmentVO;
import com.swpu.myopia_management.model.vo.AvailableReservableNumberVO;
import com.swpu.myopia_management.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ReservationController
 * 预约挂号
 * @author russell
 * @date 2026/1/28
 */
@RestController
@RequestMapping("/reservation")
@Slf4j
@Tag(name = "预约挂号", description = "预约挂号相关接口")
@Validated
public class ReservationController {
    @Resource
    private ReservationService reservationService;

    /**
     * 获取全部时间段可预约号源数量
     * @param requestDTO 可预约号源数量请求DTO
     * @return 全部时间段可预约号源数量列表
     */
    @PostMapping("/numbers")
    @Operation(summary = "获取可预约号源数量(全部时间段)")
    @SaCheckRole(value = {UserType.PARENT, UserType.ADMIN}, mode = SaMode.OR)
    public Result<List<AvailableReservableNumberVO>> getReservableNumbers(@RequestBody @Valid ReservableNumberRequestDTO requestDTO) {
        log.info("获取全部时间段可预约号源请求：{}", requestDTO);
        List<AvailableReservableNumberVO> ret = reservationService.getReservableNumbers(requestDTO);
        log.info("可预约号源数量：{}", ret);
        return Result.success(ret);
    }

    /**
     * 获取指定时间段可预约号源数量
     * @param requestDTO 可预约号源数量请求DTO
     * @return 可预约号源数量
     */
    @PostMapping("/number")
    @Operation(summary = "获取可预约号源数量(指定时间段)")
    @SaCheckRole(value = {UserType.PARENT, UserType.ADMIN}, mode = SaMode.OR)
    public Result<Integer> getReservableNumber(@RequestBody @Valid ReservableNumberRequestDTO requestDTO) {
        log.info("获取可预约号源数量请求：{}", requestDTO);
        try {
            Integer number = reservationService.getReservableNumber(requestDTO);
            log.info("可预约号源数量：{}", number);
            return Result.success(number);
        } catch (BusinessException e) {
            log.error("{}", e.getMessage());
            return Result.error(e.getCode(), e.getMessage());
        }
    }

    /**
     * 预约挂号
     * @param requestDTO 预约挂号请求DTO
     * @return 预约详情VO
     */
    @PostMapping
    @Operation(summary = "预约挂号", description = "预约开始时间与当前时间不能小于半小时")
    @SaCheckRole(UserType.PARENT)
    public Result<AppointmentVO> createReservation(@RequestBody @Valid ReservationRequestDTO requestDTO) {
        log.info("预约挂号请求：{}", requestDTO);
        try {
            AppointmentVO appointmentVO = reservationService.createReservation(requestDTO);
            log.info("预约成功：{}", appointmentVO);
            return Result.success(appointmentVO);
        } catch (BusinessException e) {
            log.error("预约失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消预约记录
     * @param id 预约记录ID
     * @return 取消结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "取消预约记录")
    @SaCheckRole(UserType.PARENT)
    public Result<String> cancelReservation(@PathVariable @Parameter(description = "预约记录ID") String id) {
        log.info("取消预约记录：{}", id);
        try {
            reservationService.cancelReservation(id);
            return Result.success();
        } catch (BusinessException e) {
            log.error("取消预约记录失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据患者id获取预约记录
     * @param patientId 患者ID
     * @return 预约记录列表
     */
    @GetMapping("/record")
    @Operation(summary = "根据患者id获取预约记录")
    @SaCheckRole(UserType.PARENT)
    public Result<List<AppointmentVO>> getReservationRecords(@RequestParam @Parameter(description = "学生患者ID") String patientId) {
        log.info("获取预约记录请求：{}", patientId);
        List<AppointmentVO> list = reservationService.getReservationRecords(patientId);
        log.info("预约记录：{}", list);
        return Result.success(list);
    }

    /**
     * 根据预约记录id获取预约记录
     * @param id 预约记录ID
     * @return 预约记录
     */
    @GetMapping("/record/{id}")
    @Operation(summary = "根据预约记录id获取预约记录")
    public Result<AppointmentVO> getReservationRecordById(@PathVariable("id") String id) {
        log.info("根据预约记录id获取预约记录请求：{}", id);
        AppointmentVO appointmentVO = reservationService.getReservationRecordById(id);
        if (appointmentVO == null) {
            log.error("预约记录{}不存在", id);
            return Result.error(ResultCode.NOT_FOUND.getCode(), "预约记录不存在");
        }
        log.info("预约记录：{}", appointmentVO);
        return Result.success(appointmentVO);
    }

    /**
     * 医生加号
     * @param requestDTO 医生加号请求DTO
     * @return 预约详情VO
     */
    @PostMapping("/doctor/add")
    @Operation(summary = "医生加号", description = "医生为患者加号，通过身份证号和姓名匹配患者，自动增加号源")
    @SaCheckRole(UserType.DOCTOR)
    public Result<AppointmentVO> doctorAddReservation(@RequestBody @Valid DoctorAddReservationRequestDTO requestDTO) {
        log.info("医生加号请求：{}", requestDTO);
        try {
            AppointmentVO appointmentVO = reservationService.doctorAddReservation(requestDTO);
            log.info("医生加号成功：{}", appointmentVO);
            return Result.success(appointmentVO);
        } catch (BusinessException e) {
            log.error("医生加号失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 医生按用户ID添加预约
     * @param requestDTO 医生按用户ID添加预约请求DTO
     * @return 预约详情VO
     */
    @PostMapping("/doctor/add-by-user-id")
    @Operation(summary = "医生按用户ID添加预约", description = "医生通过患者用户ID直接为患者添加某日的预约，自动增加号源")
    @SaCheckRole(UserType.DOCTOR)
    public Result<AppointmentVO> doctorAddReservationByUserId(@RequestBody @Valid DoctorAddReservationByUserIdRequestDTO requestDTO) {
        log.info("医生按用户ID添加预约请求：{}", requestDTO);
        try {
            AppointmentVO appointmentVO = reservationService.doctorAddReservationByUserId(requestDTO);
            log.info("医生按用户ID添加预约成功：{}", appointmentVO);
            return Result.success(appointmentVO);
        } catch (BusinessException e) {
            log.error("医生按用户ID添加预约失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
