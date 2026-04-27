package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.*;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.*;
import com.swpu.myopia_management.model.dto.DoctorAddReservationByUserIdRequestDTO;
import com.swpu.myopia_management.model.dto.DoctorAddReservationRequestDTO;
import com.swpu.myopia_management.model.dto.ReservableNumberRequestDTO;
import com.swpu.myopia_management.model.dto.ReservationRequestDTO;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.AppointmentVO;
import com.swpu.myopia_management.model.vo.AvailableReservableNumberVO;
import com.swpu.myopia_management.model.vo.UserVoucherVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.*;
import com.swpu.myopia_management.service.*;
import com.swpu.myopia_management.service.IWeChatNotificationService;
import com.swpu.myopia_management.service.IWeChatNotificationService;
import com.swpu.myopia_management.util.SessionUtil;
import com.swpu.myopia_management.util.TimeUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * ReservationServiceImpl
 * 预约记录服务实现类
 * @author russell
 * @date 2026/1/28
 */
@Service
@Slf4j
public class ReservationServiceImpl extends ServiceImpl<AppointmentScheduleMapper, AppointmentSchedule> implements ReservationService {
    @Resource
    private ScheduleReleaseMapper scheduleReleaseMapper;
    @Resource
    private UserVoucherMapper userVoucherMapper;

    @Resource
    private AppointmentScheduleMapper appointmentScheduleMapper;

    @Resource
    private HospitalInfoService institutionService;

    @Resource
    private RedisService redisService;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private IdentifierGenerator identifierGenerator;

    @Resource
    private ApplicationContext applicationContext;

    @Resource
    private PatientMapper patientMapper;
    
    @Resource
    private ParentMapper parentMapper;

    @Resource
    private PatientService patientService;

    @Resource
    private UserVoucherService userVoucherService;

    @Resource
    private IWeChatNotificationService weChatNotificationService;

    @Resource
    private MessageService messageService;



    /**
     * 获取可预约号源数量
     * @param requestDTO 可预约号源数量请求DTO
     * @return 可预约号源数量
     */
    @Override
    public Integer getReservableNumber(ReservableNumberRequestDTO requestDTO) {
        if (requestDTO.getTimeSlot() == null) {
            throw new BusinessException("请选择预约时间段");
        }
        List<AvailableReservableNumberVO> numbers = getNumbers(requestDTO);
        if (numbers == null || numbers.isEmpty()) {
            return 0;
        } else {
            Integer count = numbers.get(0).getAvailableNumber();
            if (count == null) {
                return 0;
            }
            return count;
        }
    }

    /**
     * 获取可预约号源数量（多时间段）
     *
     * @param requestDTO 可预约号源数量请求DTO
     * @return 可预约号源数量列表
     */
    @Override
    public List<AvailableReservableNumberVO> getReservableNumbers(ReservableNumberRequestDTO requestDTO) {
        requestDTO.setTimeSlot(null);
        return getNumbers(requestDTO);
    }

    /**
     * 查询号源
     */
    private List<AvailableReservableNumberVO> getNumbers(ReservableNumberRequestDTO requestDTO) {
        // 缓存中获取
        String institutionId = requestDTO.getInstitutionId();
        LocalDate date = requestDTO.getDate();
        List<AvailableReservableNumberVO> cache = getNumberSourceCache(institutionId, date);
        if (CollectionUtil.isNotEmpty(cache)) {
            if (requestDTO.getTimeSlot() != null) {
                cache = cache.stream().filter(c -> c.getTimeSlot().equals(requestDTO.getTimeSlot())).collect(Collectors.toList());
            }
            return cache;
        }
        // 查询数据库
        List<ScheduleRelease> list = scheduleReleaseMapper.getReservableNumbers(institutionId, date, requestDTO.getTimeSlot());
        Map<Integer, Integer> map = list.stream().collect(Collectors.toMap(ScheduleRelease::getTimeSlot, ScheduleRelease::getAvailableSlots));
        List<AvailableReservableNumberVO> ret = new ArrayList<>();
        // 构造返回集合
        for (TimeSlotEnum value : TimeSlotEnum.getValues()) {
            ret.add(AvailableReservableNumberVO.builder().
                    description(value.getDescription()).
                    timeSlot(value.getCode()).
                    availableNumber(map.getOrDefault(value.getCode(), 0)).build());
        }
        // 设置缓存
        AvailableAppointmentSlotKey prefix = AvailableAppointmentSlotKey.get;
        // 过期时间为当天截止时间
        prefix.setExpireSeconds(TimeUtil.timeToMidnight());
        redisService.setList(prefix,
                institutionId + ":"
                        + date, ret);

        return ret;
    }

    /**
     * 获取可预约号源数量缓存
     * @param institutionId 机构ID
     * @param date 预约日期
     * @return 可预约号源数量缓存
     */
    private List<AvailableReservableNumberVO> getNumberSourceCache(String institutionId, LocalDate date) {
        return redisService.getList(AvailableAppointmentSlotKey.get,
                institutionId + ":"
                        + date, AvailableReservableNumberVO.class);
    }

    /**
     * 获取用户当前机构的可使用优惠券id
      * @param userId 用户ID
     * @param institutionId 预约机构ID
     * @param type 优惠券类型
     * @return 用户当前机构的可使用优惠券id
     */
    private String getUsableVoucher(String userId, String institutionId, Integer type) {
        String userVoucherId = null;
        List<UserVoucherVO> cache = redisService.getList(VoucherPrefix.getUserVoucher,
                userId, UserVoucherVO.class);
        if (CollectionUtil.isNotEmpty(cache)) {
            for (UserVoucherVO userVoucherVO : cache) {
                if (userVoucherVO.getStatus().equals(UserVoucherStateEnum.UNUSED.getCode())) {
                    // 优先使用通用优惠券
                    if (userVoucherVO.getType().equals(VoucherTypeEnum.UNIVERSAL_COUPON.getCode())) {
                        userVoucherId = userVoucherVO.getId();
                    }
                    if (userVoucherVO.getInstitutionId().equals(institutionId) && userVoucherVO.getType().equals(type)) {
                        userVoucherId = userVoucherVO.getId();
                        break;
                    }
                }
            }
        } else {
            // 查询数据库
            List<UserVoucherVO> userVouchers = userVoucherMapper.getVoucher(userId, null, UserVoucherStateEnum.UNUSED.getCode());
            for (UserVoucherVO userVoucherVO : userVouchers) {
                // 优先使用通用优惠券
                if (userVoucherVO.getType().equals(VoucherTypeEnum.UNIVERSAL_COUPON.getCode())) {
                    userVoucherId = userVoucherVO.getId();
                }
                if (userVoucherVO.getInstitutionId().equals(institutionId)) {
                    userVoucherId = userVoucherVO.getId();
                    break;
                }
            }
        }
        return userVoucherId;
    }

    /**
     * 预约挂号
     * @param requestDTO 预约挂号请求DTO
     * @return 预约详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentVO createReservation(ReservationRequestDTO requestDTO) {
        if (requestDTO.getPatientId() == null) {
            throw new BusinessException("请先选择当前学生信息");
        }
        // 预约时间检查
        LocalDate date = requestDTO.getDate();
        Integer timeSlot = requestDTO.getTimeSlot();
        if (date.isBefore(LocalDate.now())) {
            throw new BusinessException("不能预约过去的日期");
        }
        int difference = TimeUtil.timeToSpecifiedTime(date,
                TimeSlotEnum.fromCode(timeSlot).getStartTime());
        if (difference < 30) {
            throw new BusinessException("预约开始时间与当前时间不能小于半小时");
        }
        User user = (User) SessionUtil.getUserInfo();
        if (user == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }
        String userId = user.getId();
        // 检查用户是否绑定该学生信息,如果没有直接抛出异常
        Patient patient = patientMapper.selectById(requestDTO.getPatientId());
        if (patient == null) {
            throw new BusinessException("未找到对应的学生患者信息");
        }
        Parent parent = parentMapper.selectById(patient.getParentId());
        String phone = parent.getPhone();
        String role = SessionUtil.getUserRole();
        if (!phone.equals(StpUtil.getLoginId())&&!role.equals(UserType.DOCTOR)){
            throw new BusinessException("无权限预约该学生信息");
        }
        // 检查家长剩余取消预约次数
        if (parent.getRemainingCancelCount() <= 0) {
            throw new BusinessException("因取消预约次数过多，已限制您本月的预约");
        }
        String institutionId = requestDTO.getInstitutionId();
//        // 判断用户是否有当前机构的可使用优惠券
//        String userVoucherId = getUsableVoucher(userId, institutionId, type);
//        if (userVoucherId == null) {
//            // 自动领取通用优惠券
//            Integer remainingCouponCount = user.getRemainingCouponCount();
//            if (remainingCouponCount == null || remainingCouponCount <= 0) {
//                throw new BusinessException("用户本月公益券使用次数已到上限");
//            }
//            userVoucherId = userVoucherService.autoReceiveVoucher(user);
//            if (userVoucherId == null) {
//                throw new BusinessException("系统繁忙中，请手动领取专项券后重试");
//            }
////                throw new BusinessException("暂无可使用优惠券");
//        }
        // 检查用户历史预约记录
        List<AppointmentVO> history = getReservationRecords(requestDTO.getPatientId());
        boolean isFirstVisit = true;
        if (CollectionUtil.isNotEmpty(history)) {
            for (AppointmentVO appointmentVO : history) {
                if (appointmentVO.getInstitutionId().equals(institutionId)) {
                    if (appointmentVO.getStatus().equals(AppointmentStateEnum.COMPLETED.getCode())) {
                        // 如果已就诊过，该机构则不是初诊
                        isFirstVisit = false;
                    }
                    if (appointmentVO.getScheduleDate().equals(date)
                            && appointmentVO.getTimeSlot().equals(timeSlot)
                            && !appointmentVO.getStatus().equals(AppointmentStateEnum.CANCELLED.getCode())
                    ) {
                        throw new BusinessException("您已预约过该时段，不能重复预约");
                    }
                }
            }
        }
//        if (isFirstVisit && type.equals(SourceTypeEnum.VISUAL_FUNCTION_TRAINING.getCode())) {
//            throw new BusinessException("首次不能预约视功能训练，请先预约检查");
//        }
        List<ScheduleRelease> list = scheduleReleaseMapper.getReservableNumbers(institutionId, date, timeSlot);
        if (CollectionUtil.isEmpty(list)) {
            throw new BusinessException("该时间段不可预约");
        }
        Integer reservableNumber = list.get(0).getAvailableSlots();
        if (reservableNumber == null || reservableNumber <= 0) {
            throw new BusinessException("该时间段已无号源");
        }

        // redisson分布式锁
        ReservationPrefix prefix = ReservationPrefix.get;
        RLock lock = redissonClient.getLock(prefix.getPrefix() + institutionId + ":" +
                date + ":" + timeSlot);
        try {
            // 获取锁成功
            // 等待获取锁的时间设为3秒，锁过期时间保持默认的30秒
            boolean isLock = lock.tryLock(3, TimeUnit.SECONDS);
            if (!isLock) {
                throw new BusinessException("网络错误");
            }
            // 生成预约
            ReservationService proxy = applicationContext.getBean(ReservationService.class);
            return proxy.reserve(requestDTO, userId, isFirstVisit);
        } catch (InterruptedException e) {
            throw new RuntimeException("未知异常，请联系管理员");
        } finally {
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }


    /**
     * 预约
     * @return 预约记录ID
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public AppointmentVO reserve(ReservationRequestDTO requestDTO, String userId, boolean isFirstVisit) {

        String institutionId = requestDTO.getInstitutionId();
        LocalDate date = requestDTO.getDate();
        Integer timeSlot = requestDTO.getTimeSlot();
        // 二次检查号源
        List<ScheduleRelease> list = scheduleReleaseMapper.getReservableNumbers(institutionId, date, timeSlot);
        Integer reservableNumber = list.get(0).getAvailableSlots();
        String numberSourceId = list.get(0).getId();
        if (reservableNumber == null || reservableNumber <= 0) {
            throw new BusinessException("该时间段已无号源");
        }
        String patientId = requestDTO.getPatientId();
        Integer type = requestDTO.getType();
        // 构建预约记录
        AppointmentSchedule appointmentSchedule = AppointmentSchedule.builder()
                .patientId(patientId)
                .scheduleDate(date)
                .institutionId(institutionId)
                .isFirstVisit(isFirstVisit)
                .status(AppointmentStateEnum.WAITING.getCode())
                .appointmentType(type)
                .releaseId(numberSourceId)
                .timeSlot(timeSlot)
                .build();
        // 生成预约记录ID
        String id = identifierGenerator.nextId(appointmentSchedule).toString();
        appointmentSchedule.setId(id);
        // 幂等处理，防止重复预约
        AppointmentSchedule one = this.getOne(new LambdaQueryWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getInstitutionId, institutionId)
                .eq(AppointmentSchedule::getPatientId, patientId)
                .eq(AppointmentSchedule::getScheduleDate, date)
                .eq(AppointmentSchedule::getTimeSlot, timeSlot)
                .ne(AppointmentSchedule::getStatus, AppointmentStateEnum.CANCELLED.getCode()));
        if (one != null) {
            throw new BusinessException("您已预约过该时段，不能重复预约");
        }
//        // 消耗优惠券
//        int updated = userVoucherMapper.update(new LambdaUpdateWrapper<UserVoucher>()
//                .set(UserVoucher::getStatus, UserVoucherStateEnum.USED.getCode())
//                .set(UserVoucher::getUsedInstitutionId, institutionId)
//                .set(UserVoucher::getOrderNumber, id)
//                .set(UserVoucher::getUsedTime, LocalDateTime.now())
//                // 幂等处理，确保多次预约只有一次生效
//                .eq(UserVoucher::getStatus, UserVoucherStateEnum.UNUSED.getCode())
//                .eq(UserVoucher::getId, userVoucherId));
//        if (updated <= 0) {
//            throw new BusinessException("网络错误");
//        }
        // 扣减号源数
        int update = scheduleReleaseMapper.update(new LambdaUpdateWrapper<ScheduleRelease>()
                .set(ScheduleRelease::getAvailableSlots, reservableNumber - 1)
                .eq(ScheduleRelease::getInstitutionId, institutionId)
                .eq(ScheduleRelease::getReleaseDate, date)
                .eq(ScheduleRelease::getTimeSlot, timeSlot));
        if (update <= 0) {
            throw new BusinessException("号源不足");
        }
        // 保存预约记录
        appointmentScheduleMapper.create(appointmentSchedule);
        // 删除号源缓存
        redisService.delete(AvailableAppointmentSlotKey.get, institutionId + ":" + date);
        // 删除历史预约记录缓存
        redisService.delete(HospitalRecordPrefix.appointmentScheduleDetailToday, institutionId);
        redisService.delete(HospitalRecordPrefix.voucherUsageToday, institutionId);
        redisService.delete(ReservationRecordKey.getByRecordId, id);
        redisService.delete(ReservationRecordKey.getByPatientId, patientId);
//        // 删除优惠券缓存
//        redisService.delete(VoucherPrefix.getUserVoucher, userId);
        // 删除患者分页缓存
        redisService.deleteByPattern(PatientPagePrefix.PATIENT_PAGE);
        // 更新预约数缓存
        redisService.incr(HospitalRecordPrefix.appointmentScheduleCountToday, institutionId);
        
        // 发送预约成功微信通知（异步，不阻塞主流程）
        try {
            Patient patient = patientMapper.selectById(patientId);
            String patientName = patient != null ? patient.getName() : "";
            String institutionName = institutionService.getInfo(institutionId).getName();
            String timeSlotDesc = TimeSlotEnum.fromCode(timeSlot).getDescription();
            
            // 获取家长手机号
            Parent parent = parentMapper.selectById(patient.getParentId());
            String parentPhone = parent != null ? parent.getPhone() : null;
            
            // 使用异步方式发送通知，避免影响主流程
            String finalPatientName = patientName;
            String finalInstitutionName = institutionName;
            String finalTimeSlotDesc = timeSlotDesc;
            String finalPatientId = patientId;
            String finalParentPhone = parentPhone;
            java.util.concurrent.CompletableFuture.runAsync(() -> {
                weChatNotificationService.sendReservationSuccessNotification(
                        finalPatientId, finalPatientName, finalInstitutionName, 
                        type, date.toString(), finalTimeSlotDesc);
                
                // 同步发送站内通知
                if (StrUtil.isNotBlank(finalParentPhone)) {
                    String inAppTitle = "预约成功通知";
                    String inAppContent = "患者【" + finalPatientName + "】预约成功\n医院：" + finalInstitutionName 
                            + "\n时间：" + date + " " + finalTimeSlotDesc 
                            + "\n类型：" + (type == 1 ? "常规检查" : "视功能训练");
                    messageService.sendInAppNotification(finalParentPhone, inAppTitle, inAppContent);
                }
            });
        } catch (Exception e) {
            log.error("发送预约成功通知异常", e);
        }
        
        AppointmentVO appointmentVO = new AppointmentVO();
        BeanUtils.copyProperties(appointmentSchedule, appointmentVO);
        appointmentVO.setInstitutionName(institutionService.getInfo(institutionId).getName());
        appointmentVO.setAppointmentTypeDesc(SourceTypeEnum.getDescriptionByCode(type));
        appointmentVO.setTimeSlotDesc(TimeSlotEnum.fromCode(appointmentVO.getTimeSlot()).getDescription());
        // 设置患者名称
        Patient patient = patientMapper.selectById(patientId);
        if (patient != null) {
            appointmentVO.setPatientName(patient.getName());
        }
        return appointmentVO;
    }

    /**
     * 取消预约记录
     * @param id 预约记录ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(String id) {
        AppointmentSchedule appointmentSchedule = this.getById(id);
        if (!appointmentSchedule.getStatus().equals(AppointmentStateEnum.WAITING.getCode())) {
            throw new BusinessException("不能取消已完成的预约");
        }
        appointmentScheduleMapper.update(new LambdaUpdateWrapper<AppointmentSchedule>()
                .set(AppointmentSchedule::getStatus, AppointmentStateEnum.CANCELLED.getCode())
                .eq(AppointmentSchedule::getId, id));
        // 更改号源
        String releaseId = appointmentSchedule.getReleaseId();
        ScheduleRelease scheduleRelease = scheduleReleaseMapper.selectById(releaseId);
        scheduleReleaseMapper.update(new LambdaUpdateWrapper<ScheduleRelease>()
                .set(ScheduleRelease::getAvailableSlots, scheduleRelease.getAvailableSlots() + 1)
                .eq(ScheduleRelease::getId, releaseId));
        // 减少剩余可取消预约次数
        Parent parent = parentMapper.selectOne(new LambdaQueryWrapper<Parent>()
                .eq(Parent::getPhone, StpUtil.getLoginIdAsString()));
        int remainingCancelCount = parent.getRemainingCancelCount() - 1;
        if (remainingCancelCount < 0) {
            remainingCancelCount = 0;
        }
        parent.setRemainingCancelCount(remainingCancelCount);
        parentMapper.updateById(parent);
        // 刷新缓存
        redisService.delete(AvailableAppointmentSlotKey.get,
                scheduleRelease.getInstitutionId() + ":"
                        + scheduleRelease.getReleaseDate());
        redisService.delete(HospitalRecordPrefix.appointmentScheduleDetailToday, scheduleRelease.getInstitutionId());
        redisService.delete(ReservationRecordKey.getByPatientId, appointmentSchedule.getPatientId());
        redisService.delete(ReservationRecordKey.getByRecordId, id);
//        // 获取正确的 userId（家长手机号）来删除优惠券缓存
//        Patient patient = patientMapper.selectById(appointmentSchedule.getPatientId());
//        if (patient != null && patient.getParentId() != null) {
//            Parent parent = parentMapper.selectById(patient.getParentId());
//            if (parent != null && parent.getPhone() != null) {
//                redisService.delete(VoucherPrefix.getUserVoucher, parent.getPhone());
//            }
//        }
        // 删除患者分页缓存
        redisService.deleteByPattern(PatientPagePrefix.PATIENT_PAGE);
    }

    /**
     * 根据患者id获取预约记录
     * @param patientId 患者ID
     * @return 预约记录列表
     */
    @Override
    public List<AppointmentVO> getReservationRecords(String patientId) {
        // 先查缓存
        List<AppointmentVO> cache = redisService.getList(ReservationRecordKey.getByPatientId, patientId, AppointmentVO.class);
        if (CollectionUtil.isNotEmpty(cache)) {
            return cache;
        }
        // 查询数据库
        List<AppointmentSchedule> appointmentSchedules = this.list(new LambdaQueryWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getPatientId, patientId)
                // 改为显示所有记录
//                .ne(AppointmentSchedule::getStatus, AppointmentStateEnum.CANCELLED.getCode())
        );
        if (CollectionUtil.isEmpty(appointmentSchedules)) {
            return ListUtil.empty();
        }
        // 排序：未就诊(0) > 已就诊(2) > 就诊中(1) > 取消(-1)，同状态按时间倒序
        appointmentSchedules.sort((a, b) -> {
            int priorityA = a.getStatus() == AppointmentStateEnum.WAITING.getCode() ? 5 : a.getStatus();
            int priorityB = b.getStatus() == AppointmentStateEnum.WAITING.getCode() ? 5 : b.getStatus();
            if (priorityA != priorityB) {
                // 优先级高的在前
                return Integer.compare(priorityB, priorityA);
            }
            // 创建时间倒序
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
        List<AppointmentVO> list = new ArrayList<>(appointmentSchedules.size());
        // 批量获取患者名称，避免N+1查询
        List<String> patientIds = appointmentSchedules.stream()
                .map(AppointmentSchedule::getPatientId)
                .distinct()
                .collect(Collectors.toList());
        Map<String, String> patientNameMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(patientIds)) {
            List<Patient> patients = patientMapper.selectBatchIds(patientIds);
            patientNameMap = patients.stream()
                    .collect(Collectors.toMap(Patient::getId, Patient::getName, (v1, v2) -> v1));
        }

        for (AppointmentSchedule appointmentSchedule : appointmentSchedules) {
            AppointmentVO appointmentVO = new AppointmentVO();
            BeanUtils.copyProperties(appointmentSchedule, appointmentVO);
            appointmentVO.setAppointmentTypeDesc(SourceTypeEnum.getDescriptionByCode(appointmentSchedule.getAppointmentType()));
            appointmentVO.setTimeSlotDesc(TimeSlotEnum.fromCode(appointmentSchedule.getTimeSlot()).getDescription());
            appointmentVO.setInstitutionName(institutionService.getInfo(appointmentSchedule.getInstitutionId()).getName());
            // 设置患者名称
            appointmentVO.setPatientName(patientNameMap.get(appointmentSchedule.getPatientId()));
            list.add(appointmentVO);
        }
        // 缓存结果
        redisService.setList(ReservationRecordKey.getByPatientId, patientId, list);
        return list;
    }

    /**
     * 根据预约记录ID获取预约记录
     * @param id 预约记录ID
      * @return 预约记录
     */
    @Override
    public AppointmentVO getReservationRecordById(String id) {
        AppointmentVO appointmentVO = redisService.get(ReservationRecordKey.getByRecordId, id, AppointmentVO.class);
        if (appointmentVO == null) {
            AppointmentSchedule appointmentSchedule = this.getById(id);
            if (appointmentSchedule == null) {
                return null;
            }
            appointmentVO = new AppointmentVO();
            BeanUtils.copyProperties(appointmentSchedule, appointmentVO);
            appointmentVO.setAppointmentTypeDesc(SourceTypeEnum.getDescriptionByCode(appointmentSchedule.getAppointmentType()));
            appointmentVO.setTimeSlotDesc(TimeSlotEnum.fromCode(appointmentSchedule.getTimeSlot()).getDescription());
            appointmentVO.setInstitutionName(institutionService.getInfo(appointmentSchedule.getInstitutionId()).getName());
            // 设置患者名称
            Patient patient = patientMapper.selectById(appointmentSchedule.getPatientId());
            if (patient != null) {
                appointmentVO.setPatientName(patient.getName());
            }
            redisService.set(ReservationRecordKey.getByRecordId, id, appointmentVO);
        }
        return appointmentVO;
    }

    /**
     * 医生加号
     * @param requestDTO 医生加号请求DTO
     * @return 预约详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentVO doctorAddReservation(DoctorAddReservationRequestDTO requestDTO) {
        // 1. 患者身份验证：通过身份证号和姓名匹配患者
        Patient patient = patientService.getOne(new LambdaQueryWrapper<Patient>()
                .eq(Patient::getIdCard, requestDTO.getPatientIdCard())
                .eq(Patient::getName, requestDTO.getPatientName()));
        
        if (patient == null) {
            throw new BusinessException("未找到匹配的患者信息，请确认身份证号和姓名是否正确");
        }
        
        // 2. 检查是否已在当前时间段有预约
        LambdaQueryWrapper<AppointmentSchedule> existingQuery = new LambdaQueryWrapper<>(); 
        existingQuery.eq(AppointmentSchedule::getPatientId, patient.getId())
                .eq(AppointmentSchedule::getScheduleDate, requestDTO.getScheduleDate())
                .eq(AppointmentSchedule::getTimeSlot, requestDTO.getTimeSlot())
                .eq(AppointmentSchedule::getInstitutionId, requestDTO.getInstitutionId())
                .ne(AppointmentSchedule::getStatus, AppointmentStateEnum.CANCELLED.getCode());
        
        if (this.count(existingQuery) > 0) {
            throw new BusinessException("该患者在当前时间段已有预约记录");
        }
        
        // 3. 自动对当前时间段的号源加1
        ScheduleRelease scheduleRelease = scheduleReleaseMapper.selectOne(new LambdaQueryWrapper<ScheduleRelease>()
                .eq(ScheduleRelease::getInstitutionId, requestDTO.getInstitutionId())
                .eq(ScheduleRelease::getReleaseDate, requestDTO.getScheduleDate())
                .eq(ScheduleRelease::getTimeSlot, requestDTO.getTimeSlot()));
        
        if (scheduleRelease == null) {
            // 如果当前时间段没有号源记录，则创建新的号源记录
            scheduleRelease = new ScheduleRelease();
            scheduleRelease.setInstitutionId(requestDTO.getInstitutionId());
            scheduleRelease.setReleaseDate(requestDTO.getScheduleDate());
            scheduleRelease.setTimeSlot(requestDTO.getTimeSlot());
            scheduleRelease.setType(SourceTypeEnum.GENERAL_TYPE.getCode());
            scheduleRelease.setMaxSlots(1);
            scheduleRelease.setAvailableSlots(1);
            scheduleRelease.setIsActive(true);
            scheduleReleaseMapper.insert(scheduleRelease);
        } else {
            // 如果存在号源记录，则增加可用号源数量
            scheduleReleaseMapper.update(new LambdaUpdateWrapper<ScheduleRelease>()
                    .setSql("max_slots = max_slots + 1")
                    .setSql("available_slots = available_slots + 1")
                    .eq(ScheduleRelease::getId, scheduleRelease.getId()));
        }
        
        // 4. 构造预约请求DTO，复用正常预约逻辑
        ReservationRequestDTO reservationRequest = new ReservationRequestDTO();
        reservationRequest.setPatientId(patient.getId());
        reservationRequest.setInstitutionId(requestDTO.getInstitutionId());
        reservationRequest.setDate(requestDTO.getScheduleDate());
        reservationRequest.setTimeSlot(requestDTO.getTimeSlot());
        reservationRequest.setType(requestDTO.getAppointmentType());
        
        // 5. 调用正常的预约方法
        return applicationContext.getBean(ReservationService.class).createReservation(reservationRequest);
    }

    /**
     * 医生按用户ID添加预约
     * @param requestDTO 医生按用户ID添加预约请求DTO
     * @return 预约详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentVO doctorAddReservationByUserId(DoctorAddReservationByUserIdRequestDTO requestDTO) {
        // 1. 通过用户ID查询患者信息
        Patient patient = patientMapper.selectOne(new LambdaQueryWrapper<Patient>()
                .eq(Patient::getId, requestDTO.getPatientId()));
        
        if (patient == null) {
            throw new BusinessException("未找到对应的患者信息，请确认用户ID是否正确");
        }
        
        // 2. 检查是否已在当前时间段有预约
        LambdaQueryWrapper<AppointmentSchedule> existingQuery = new LambdaQueryWrapper<>(); 
        existingQuery.eq(AppointmentSchedule::getPatientId, patient.getId())
                .eq(AppointmentSchedule::getScheduleDate, requestDTO.getScheduleDate())
                .eq(AppointmentSchedule::getTimeSlot, requestDTO.getTimeSlot())
                .eq(AppointmentSchedule::getInstitutionId, requestDTO.getInstitutionId())
                .ne(AppointmentSchedule::getStatus, AppointmentStateEnum.CANCELLED.getCode());
        
        if (this.count(existingQuery) > 0) {
            throw new BusinessException("该患者在当前时间段已有预约记录");
        }
        
        // 3. 自动对当前时间段的号源加1
        ScheduleRelease scheduleRelease = scheduleReleaseMapper.selectOne(new LambdaQueryWrapper<ScheduleRelease>()
                .eq(ScheduleRelease::getInstitutionId, requestDTO.getInstitutionId())
                .eq(ScheduleRelease::getReleaseDate, requestDTO.getScheduleDate())
                .eq(ScheduleRelease::getTimeSlot, requestDTO.getTimeSlot()));
        
        if (scheduleRelease == null) {
            // 如果当前时间段没有号源记录，则创建新的号源记录
            scheduleRelease = new ScheduleRelease();
            scheduleRelease.setInstitutionId(requestDTO.getInstitutionId());
            scheduleRelease.setReleaseDate(requestDTO.getScheduleDate());
            scheduleRelease.setTimeSlot(requestDTO.getTimeSlot());
            scheduleRelease.setType(SourceTypeEnum.GENERAL_TYPE.getCode());
            scheduleRelease.setMaxSlots(1);
            scheduleRelease.setAvailableSlots(1);
            scheduleRelease.setIsActive(true);
            scheduleReleaseMapper.insert(scheduleRelease);
        } else {
            // 如果存在号源记录，则增加可用号源数量
            scheduleReleaseMapper.update(new LambdaUpdateWrapper<ScheduleRelease>()
                    .setSql("max_slots = max_slots + 1")
                    .setSql("available_slots = available_slots + 1")
                    .eq(ScheduleRelease::getId, scheduleRelease.getId()));
        }
        
        // 4. 构造预约请求DTO，复用正常预约逻辑
        ReservationRequestDTO reservationRequest = new ReservationRequestDTO();
        reservationRequest.setPatientId(patient.getId());
        reservationRequest.setInstitutionId(requestDTO.getInstitutionId());
        reservationRequest.setDate(requestDTO.getScheduleDate());
        reservationRequest.setTimeSlot(requestDTO.getTimeSlot());
        reservationRequest.setType(requestDTO.getAppointmentType());
        
        // 5. 调用正常的预约方法
        return applicationContext.getBean(ReservationService.class).createReservation(reservationRequest);
    }

    /**
     * 更改诊疗状态为已就诊
     * @param patientId 患者ID
     * @param appointmentId 预约ID
     */
    @Override
    public void finishTreatment(String patientId, String appointmentId) {
        boolean update = this.update(new LambdaUpdateWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getId, appointmentId)
                .eq(AppointmentSchedule::getPatientId, patientId)
                .eq(AppointmentSchedule::getStatus, AppointmentStateEnum.IN_PROGRESS.getCode())
                .set(AppointmentSchedule::getStatus, AppointmentStateEnum.COMPLETED.getCode()));

        if (!update) {
            throw new BusinessException("诊疗状态更改失败");
        }
        redisService.deleteByPattern(PatientPagePrefix.PATIENT_PAGE);
        redisService.delete(ReservationRecordKey.getByPatientId, patientId);
        redisService.delete(ReservationRecordKey.getByRecordId, appointmentId);
    }

    /**
     * 将预约记录更新为已就诊状态
     */
    @Override
    public void updateAppointmentRecordsToVisited() {
        LocalDate today = LocalDate.now();
        log.info("开始执行预约记录转已就诊任务，当前日期：{}", today);
        List<AppointmentSchedule> inProgressAppointments = this.list(new LambdaQueryWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getStatus, AppointmentStateEnum.IN_PROGRESS.getCode())
                .lt(AppointmentSchedule::getScheduleDate, today));
        if (CollectionUtil.isEmpty(inProgressAppointments)) {
            log.info("未找到需要更新的就诊中预约记录");
            return;
        }
        log.info("查询到{}条就诊中的预约记录", inProgressAppointments.size());
        List<String> patientIds = inProgressAppointments.stream()
                .map(AppointmentSchedule::getPatientId)
                .distinct()
                .collect(Collectors.toList());
        List<Patient> patients = patientMapper.selectList(new LambdaQueryWrapper<Patient>()
                .in(Patient::getId, patientIds)
                .select(Patient::getId, Patient::getIsGlasses));
        // 过滤掉已配镜的患者，不更新其预约记录
        Set<String> excludePatientIds = patients.stream()
                .filter(Objects::nonNull)  // 先过滤 null 对象
                .filter(p -> p.getIsGlasses() != null && p.getIsGlasses() == 1)
                .map(Patient::getId)
                .collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(excludePatientIds)) {
            log.info("排除{}个已配镜患者，不更新其预约记录", excludePatientIds.size());
        }
        List<String> updateAppointmentIds = inProgressAppointments.stream()
                .filter(a -> !excludePatientIds.contains(a.getPatientId()))
                .map(AppointmentSchedule::getId)
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(updateAppointmentIds)) {
            this.update(new LambdaUpdateWrapper<AppointmentSchedule>()
                    .in(AppointmentSchedule::getId, updateAppointmentIds)
                    .set(AppointmentSchedule::getStatus, AppointmentStateEnum.COMPLETED.getCode()));
            log.info("成功更新{}条预约记录为已就诊状态", updateAppointmentIds.size());
        }
        for (AppointmentSchedule appointment : inProgressAppointments) {
            if (!excludePatientIds.contains(appointment.getPatientId())) {
                redisService.delete(ReservationRecordKey.getByPatientId, appointment.getPatientId());
                redisService.delete(ReservationRecordKey.getByRecordId, appointment.getId());
            }
        }
        redisService.deleteByPattern(PatientPagePrefix.PATIENT_PAGE);
        log.info("预约记录转已就诊任务执行完成");
    }

    /**
     * 自动完成过期未接诊的预约记录
     */
    @Override
    public void autoCompleteExpiredAppointments() {
        List<AppointmentSchedule> waitingAppointments = this.list(new LambdaQueryWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getStatus, AppointmentStateEnum.WAITING.getCode())
                // 今日及之前未接诊的记录（23点执行）
                .le(AppointmentSchedule::getScheduleDate, LocalDate.now()));
        if (CollectionUtil.isEmpty(waitingAppointments)) {
            return;
        }
        // 批量更新
        this.update(new LambdaUpdateWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getStatus, AppointmentStateEnum.WAITING.getCode())
                .le(AppointmentSchedule::getScheduleDate, LocalDate.now())
                .set(AppointmentSchedule::getStatus, AppointmentStateEnum.EXPIRED.getCode()));

        for (AppointmentSchedule appointmentSchedule : waitingAppointments) {
            // 清除缓存
            redisService.delete(ReservationRecordKey.getByPatientId, appointmentSchedule.getPatientId());
            redisService.delete(ReservationRecordKey.getByRecordId, appointmentSchedule.getId());
        }
        redisService.deleteByPattern(PatientPagePrefix.PATIENT_PAGE);

//        LocalDateTime now = LocalDateTime.now();
//        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
//
//        for (AppointmentSchedule appointment : waitingAppointments) {
//            TimeSlotEnum timeSlotEnum = TimeSlotEnum.fromCode(appointment.getTimeSlot());
//            if (timeSlotEnum == null) {
//                continue;
//            }
//            LocalTime endTime = LocalTime.parse(timeSlotEnum.getEndTime(), timeFormatter);
//            LocalDateTime appointmentEndDateTime = LocalDateTime.of(appointment.getScheduleDate(), endTime);
//
//            if (appointmentEndDateTime.isBefore(now)) {
//                // 过期，更新为已过期
//                this.update(new LambdaUpdateWrapper<AppointmentSchedule>()
//                        .eq(AppointmentSchedule::getId, appointment.getId())
//                        .set(AppointmentSchedule::getStatus, AppointmentStateEnum.EXPIRED.getCode()));
//
//                // 清除缓存
//                redisService.delete(ReservationRecordKey.getByPatientId, appointment.getPatientId());
//                redisService.delete(ReservationRecordKey.getByRecordId, appointment.getId());
//            }
//        }
    }
}
