package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.DoctorAddReservationByUserIdRequestDTO;
import com.swpu.myopia_management.model.dto.DoctorAddReservationRequestDTO;
import com.swpu.myopia_management.model.dto.ReservableNumberRequestDTO;
import com.swpu.myopia_management.model.dto.ReservationRequestDTO;
import com.swpu.myopia_management.model.entity.AppointmentSchedule;
import com.swpu.myopia_management.model.vo.AppointmentVO;
import com.swpu.myopia_management.model.vo.AvailableReservableNumberVO;

import java.util.List;

public interface ReservationService extends IService<AppointmentSchedule> {
    /**
     * 获取可预约号源数量
     * @param requestDTO 可预约号源数量请求DTO
     * @return 可预约号源数量
     */
    Integer getReservableNumber(ReservableNumberRequestDTO requestDTO);

    /**
     * 获取全部时间段可预约号源数量
     *
     * @param requestDTO 可预约号源数量请求DTO
     * @return 全部时间段可预约号源数量列表
     */
    List<AvailableReservableNumberVO> getReservableNumbers(ReservableNumberRequestDTO requestDTO);

    /**
     * 根据患者id获取预约记录
     * @param patientId 患者ID
     * @return 预约记录列表
     */
    List<AppointmentVO> getReservationRecords(String patientId);

    /**
     * 创建预约记录
     *
     * @param requestDTO 预约挂号请求DTO
     * @return 预约详情VO
     */
    AppointmentVO createReservation(ReservationRequestDTO requestDTO);

    /**
     * 取消预约记录
     * @param id 预约记录ID
     */
    void cancelReservation(String id);

    AppointmentVO reserve(ReservationRequestDTO requestDTO, String userId, boolean isFirstVisit);

    /**
     * 医生加号
     * @param requestDTO 医生加号请求DTO
     * @return 预约详情VO
     */
    AppointmentVO doctorAddReservation(DoctorAddReservationRequestDTO requestDTO);

    /**
     * 医生按用户ID添加预约
     * @param requestDTO 医生按用户ID添加预约请求DTO
     * @return 预约详情VO
     */
    AppointmentVO doctorAddReservationByUserId(DoctorAddReservationByUserIdRequestDTO requestDTO);

    /**
     * 根据ID获取预约记录
      * @param id 预约记录ID
      * @return 预约记录
     */
    AppointmentVO getReservationRecordById(String id);

    /**
     * 结束治疗
      * @param patientId 患者ID
      * @param appointmentId 预约ID
     */
    void finishTreatment(String patientId, String appointmentId);

    /**
     * 自动完成过期未接诊的预约记录
     */
    void autoCompleteExpiredAppointments();

    void updateAppointmentRecordsToVisited();
}
