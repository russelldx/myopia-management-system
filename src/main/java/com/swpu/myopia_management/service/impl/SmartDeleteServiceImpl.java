package com.swpu.myopia_management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.AdminMapper;
import com.swpu.myopia_management.mapper.DoctorMapper;
import com.swpu.myopia_management.mapper.ParentMapper;
import com.swpu.myopia_management.mapper.StudentMapper;
import com.swpu.myopia_management.mapper.UserMapper;
import com.swpu.myopia_management.model.entity.Admin;
import com.swpu.myopia_management.model.entity.Doctor;
import com.swpu.myopia_management.model.entity.Parent;
import com.swpu.myopia_management.model.entity.Student;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.service.SmartDeleteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 逻辑删除服务实现类
 *
 */
@Service
@Slf4j
public class SmartDeleteServiceImpl implements SmartDeleteService {
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private ParentMapper parentMapper;
    
    @Autowired
    private AdminMapper adminMapper;
    
    @Autowired
    private DoctorMapper doctorMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String smartDeleteStudent(String idCard, String currentId) {
        log.info("开始智能删除学生：身份证号={}, 当前 ID={}", idCard, currentId);
        
        try {
            // 1. 物理删除同身份证号的已删除数据
            LambdaQueryWrapper<Student> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(Student::getIdCard, idCard)
                        .eq(Student::getDeleted, 1);
            int deletedCount = studentMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已物理删除旧学生数据：数量={}", deletedCount);
            }
            
            // 2. 对当前数据进行逻辑删除（使用@TableLogic 注解）
            Student student = studentMapper.selectById(currentId);
            if (student == null) {
                throw new BusinessException("学生不存在：" + currentId);
            }
            
            student.setDeleted(1);
            studentMapper.updateById(student);
            
            log.info("学生智能删除成功：当前 ID={}, 物理删除旧数据={}", currentId, deletedCount);
            return "删除成功，同时清理了 " + deletedCount + " 条历史已删除数据";
            
        } catch (Exception e) {
            log.error("学生智能删除失败：身份证号={}, 当前 ID={}, 错误={}", 
                    idCard, currentId, e.getMessage(), e);
            throw new BusinessException("智能删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String smartDeleteParent(String phone, String currentId) {
        log.info("开始智能删除家长：手机号={}, 当前 ID={}", phone, currentId);
        
        try {
            // 1. 物理删除同手机号的已删除数据
            LambdaQueryWrapper<Parent> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(Parent::getPhone, phone)
                        .eq(Parent::getDeleted, 1);
            int deletedCount = parentMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已物理删除旧家长数据：数量={}", deletedCount);
            }
            
            // 2. 对当前数据进行逻辑删除
            Parent parent = parentMapper.selectById(currentId);
            if (parent == null) {
                throw new BusinessException("家长不存在：" + currentId);
            }
            
            parent.setDeleted(1);
            parentMapper.updateById(parent);
            
            log.info("家长智能删除成功：当前 ID={}, 物理删除旧数据={}", currentId, deletedCount);
            return "删除成功，同时清理了 " + deletedCount + " 条历史已删除数据";
            
        } catch (Exception e) {
            log.error("家长智能删除失败：手机号={}, 当前 ID={}, 错误={}", 
                    phone, currentId, e.getMessage(), e);
            throw new BusinessException("智能删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String smartDeleteAdmin(String phone, String currentId) {
        log.info("开始智能删除管理员：手机号={}, 当前 ID={}", phone, currentId);
        
        try {
            // 1. 物理删除同手机号的已删除数据
            LambdaQueryWrapper<Admin> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(Admin::getPhone, phone)
                        .eq(Admin::getDeleted, 1);
            int deletedCount = adminMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已物理删除旧管理员数据：数量={}", deletedCount);
            }
            
            // 2. 对当前数据进行逻辑删除
            Admin admin = adminMapper.selectById(currentId);
            if (admin == null) {
                throw new BusinessException("管理员不存在：" + currentId);
            }
            
            admin.setDeleted(1);
            adminMapper.updateById(admin);
            
            log.info("管理员智能删除成功：当前 ID={}, 物理删除旧数据={}", currentId, deletedCount);
            return "删除成功，同时清理了 " + deletedCount + " 条历史已删除数据";
            
        } catch (Exception e) {
            log.error("管理员智能删除失败：手机号={}, 当前 ID={}, 错误={}", 
                    phone, currentId, e.getMessage(), e);
            throw new BusinessException("智能删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String smartDeleteDoctor(String phone, String currentId) {
        log.info("开始智能删除医生：手机号={}, 当前 ID={}", phone, currentId);
        
        try {
            // 1. 物理删除同手机号的已删除数据
            LambdaQueryWrapper<Doctor> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(Doctor::getPhone, phone)
                        .eq(Doctor::getDeleted, 1);
            int deletedCount = doctorMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已物理删除旧医生数据：数量={}", deletedCount);
            }
            
            // 2. 对当前数据进行逻辑删除
            Doctor doctor = doctorMapper.selectById(currentId);
            if (doctor == null) {
                throw new BusinessException("医生不存在：" + currentId);
            }
            
            doctor.setDeleted(1);
            doctorMapper.updateById(doctor);
            
            log.info("医生智能删除成功：当前 ID={}, 物理删除旧数据={}", currentId, deletedCount);
            return "删除成功，同时清理了 " + deletedCount + " 条历史已删除数据";
            
        } catch (Exception e) {
            log.error("医生智能删除失败：手机号={}, 当前 ID={}, 错误={}", 
                    phone, currentId, e.getMessage(), e);
            throw new BusinessException("智能删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String smartDeleteUser(String phone, String wechatOpenId, String currentId) {
        log.info("开始智能删除用户：手机号={}, 微信 OpenID={}, 当前 ID={}", phone, wechatOpenId, currentId);
        
        try {
            int totalDeleted = 0;
            
            // 1. 物理删除同手机号的已删除数据
            if (phone != null && !phone.isEmpty()) {
                LambdaQueryWrapper<User> phoneDeleteWrapper = new LambdaQueryWrapper<>();
                phoneDeleteWrapper.eq(User::getPhone, phone)
                                 .eq(User::getDeleted, 1);
                int phoneDeletedCount = userMapper.delete(phoneDeleteWrapper);
                totalDeleted += phoneDeletedCount;
                
                if (phoneDeletedCount > 0) {
                    log.info("已物理删除旧用户数据（按手机号）：数量={}", phoneDeletedCount);
                }
            }
            
            // 2. 物理删除同微信 OpenID 的已删除数据
            if (wechatOpenId != null && !wechatOpenId.isEmpty()) {
                LambdaQueryWrapper<User> wechatDeleteWrapper = new LambdaQueryWrapper<>();
                wechatDeleteWrapper.eq(User::getWechatOpenId, wechatOpenId)
                                  .eq(User::getDeleted, 1);
                int wechatDeletedCount = userMapper.delete(wechatDeleteWrapper);
                totalDeleted += wechatDeletedCount;
                
                if (wechatDeletedCount > 0) {
                    log.info("已物理删除旧用户数据（按微信）：数量={}", wechatDeletedCount);
                }
            }
            
            // 3. 对当前数据进行逻辑删除
            User user = userMapper.selectById(currentId);
            if (user == null) {
                throw new BusinessException("用户不存在：" + currentId);
            }
            
            user.setDeleted(1);
            userMapper.updateById(user);
            
            log.info("用户智能删除成功：当前 ID={}, 物理删除旧数据={}", currentId, totalDeleted);
            return "删除成功，同时清理了 " + totalDeleted + " 条历史已删除数据";
            
        } catch (Exception e) {
            log.error("用户智能删除失败：手机号={}, 微信 OpenID={}, 当前 ID={}, 错误={}", 
                    phone, wechatOpenId, currentId, e.getMessage(), e);
            throw new BusinessException("智能删除失败：" + e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String batchSmartDeleteStudents(java.util.List<String> idCards, java.util.List<String> currentIds) {
        if (idCards == null || idCards.isEmpty() || currentIds == null || currentIds.isEmpty()) {
            return "批量删除成功，共 0 条";
        }
        
        log.info("开始批量智能删除学生：数量={}", currentIds.size());
        
        try {
            // 1. 批量物理删除同身份证号的已删除数据（一次数据库访问）
            LambdaQueryWrapper<Student> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.in(Student::getIdCard, idCards)
                        .eq(Student::getDeleted, 1);
            int deletedCount = studentMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已批量物理删除旧学生数据：数量={}", deletedCount);
            }
            
            // 2. 批量逻辑删除当前数据（一次数据库访问）
            LambdaQueryWrapper<Student> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.in(Student::getId, currentIds);
            
            Student updateEntity = new Student();
            updateEntity.setDeleted(1);
            int updatedCount = studentMapper.update(updateEntity, updateWrapper);
            
            log.info("学生批量智能删除成功：逻辑删除={}, 物理删除旧数据={}", updatedCount, deletedCount);
            return String.format("批量删除成功，共 %d 条，同时清理了 %d 条历史已删除数据", updatedCount, deletedCount);
            
        } catch (Exception e) {
            log.error("学生批量智能删除失败：错误={}", e.getMessage(), e);
            throw new BusinessException("批量智能删除失败：" + e.getMessage());
        }
    }
    
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String batchSmartDeleteUsers(java.util.List<String> phones, java.util.List<String> wechatOpenIds, java.util.List<String> currentIds) {
        if (currentIds == null || currentIds.isEmpty()) {
            return "批量删除成功，共 0 条";
        }
        
        log.info("开始批量智能删除用户：数量={}", currentIds.size());
        
        try {
            int totalDeleted = 0;
            
            // 1. 批量物理删除同手机号的已删除数据
            if (phones != null && !phones.isEmpty()) {
                LambdaQueryWrapper<User> phoneDeleteWrapper = new LambdaQueryWrapper<>();
                phoneDeleteWrapper.in(User::getPhone, phones)
                                 .eq(User::getDeleted, 1);
                int phoneDeletedCount = userMapper.delete(phoneDeleteWrapper);
                totalDeleted += phoneDeletedCount;
                
                if (phoneDeletedCount > 0) {
                    log.info("已批量物理删除同手机号的旧用户数据：数量={}", phoneDeletedCount);
                }
            }
            
            // 2. 批量物理删除同微信 OpenID 的已删除数据
            if (wechatOpenIds != null && !wechatOpenIds.isEmpty()) {
                LambdaQueryWrapper<User> openIdDeleteWrapper = new LambdaQueryWrapper<>();
                openIdDeleteWrapper.in(User::getWechatOpenId, wechatOpenIds)
                                  .eq(User::getDeleted, 1);
                int openIdDeletedCount = userMapper.delete(openIdDeleteWrapper);
                totalDeleted += openIdDeletedCount;
                
                if (openIdDeletedCount > 0) {
                    log.info("已批量物理删除同微信 OpenID 的旧用户数据：数量={}", openIdDeletedCount);
                }
            }
            
            // 3. 批量逻辑删除当前数据（一次数据库访问）
            LambdaQueryWrapper<User> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.in(User::getId, currentIds);
            
            User updateEntity = new User();
            updateEntity.setDeleted(1);
            int updatedCount = userMapper.update(updateEntity, updateWrapper);
            
            log.info("用户批量智能删除成功：逻辑删除={}, 物理删除旧数据={}", updatedCount, totalDeleted);
            return String.format("批量删除成功，共 %d 条，同时清理了 %d 条历史已删除数据", updatedCount, totalDeleted);
            
        } catch (Exception e) {
            log.error("用户批量智能删除失败：错误={}", e.getMessage(), e);
            throw new BusinessException("批量智能删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String batchSmartDeleteAdmins(java.util.List<String> phones, java.util.List<String> currentIds) {
        if (phones == null || phones.isEmpty() || currentIds == null || currentIds.isEmpty()) {
            return "批量删除成功，共 0 条";
        }
        
        log.info("开始批量智能删除管理员：数量={}", currentIds.size());
        
        try {
            // 1. 批量物理删除同手机号的已删除数据
            LambdaQueryWrapper<Admin> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.in(Admin::getPhone, phones)
                        .eq(Admin::getDeleted, 1);
            int deletedCount = adminMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已批量物理删除旧管理员数据：数量={}", deletedCount);
            }
            
            // 2. 批量逻辑删除当前数据
            LambdaQueryWrapper<Admin> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.in(Admin::getId, currentIds);
            
            Admin updateEntity = new Admin();
            updateEntity.setDeleted(1);
            int updatedCount = adminMapper.update(updateEntity, updateWrapper);
            
            log.info("管理员批量智能删除成功：逻辑删除={}, 物理删除旧数据={}", updatedCount, deletedCount);
            return String.format("批量删除成功，共 %d 条，同时清理了 %d 条历史已删除数据", updatedCount, deletedCount);
            
        } catch (Exception e) {
            log.error("管理员批量智能删除失败：错误={}", e.getMessage(), e);
            throw new BusinessException("批量智能删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String batchSmartDeleteDoctors(java.util.List<String> phones, java.util.List<String> currentIds) {
        if (phones == null || phones.isEmpty() || currentIds == null || currentIds.isEmpty()) {
            return "批量删除成功，共 0 条";
        }
        
        log.info("开始批量智能删除医生：数量={}", currentIds.size());
        
        try {
            // 1. 批量物理删除同手机号的已删除数据
            LambdaQueryWrapper<Doctor> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.in(Doctor::getPhone, phones)
                        .eq(Doctor::getDeleted, 1);
            int deletedCount = doctorMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已批量物理删除旧医生数据：数量={}", deletedCount);
            }
            
            // 2. 批量逻辑删除当前数据
            LambdaQueryWrapper<Doctor> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.in(Doctor::getId, currentIds);
            
            Doctor updateEntity = new Doctor();
            updateEntity.setDeleted(1);
            int updatedCount = doctorMapper.update(updateEntity, updateWrapper);
            
            log.info("医生批量智能删除成功：逻辑删除={}, 物理删除旧数据={}", updatedCount, deletedCount);
            return String.format("批量删除成功，共 %d 条，同时清理了 %d 条历史已删除数据", updatedCount, deletedCount);
            
        } catch (Exception e) {
            log.error("医生批量智能删除失败：错误={}", e.getMessage(), e);
            throw new BusinessException("批量智能删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String batchSmartDeleteParents(java.util.List<String> phones, java.util.List<String> currentIds) {
        if (phones == null || phones.isEmpty() || currentIds == null || currentIds.isEmpty()) {
            return "批量删除成功，共 0 条";
        }
        
        log.info("开始批量智能删除家长：数量={}", currentIds.size());
        
        try {
            // 1. 批量物理删除同手机号的已删除数据
            LambdaQueryWrapper<Parent> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.in(Parent::getPhone, phones)
                        .eq(Parent::getDeleted, 1);
            int deletedCount = parentMapper.delete(deleteWrapper);
            
            if (deletedCount > 0) {
                log.info("已批量物理删除旧家长数据：数量={}", deletedCount);
            }
            
            // 2. 批量逻辑删除当前数据
            LambdaQueryWrapper<Parent> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.in(Parent::getId, currentIds);
            
            Parent updateEntity = new Parent();
            updateEntity.setDeleted(1);
            int updatedCount = parentMapper.update(updateEntity, updateWrapper);
            
            log.info("家长批量智能删除成功：逻辑删除={}, 物理删除旧数据={}", updatedCount, deletedCount);
            return String.format("批量删除成功，共 %d 条，同时清理了 %d 条历史已删除数据", updatedCount, deletedCount);
            
        } catch (Exception e) {
            log.error("家长批量智能删除失败：错误={}", e.getMessage(), e);
            throw new BusinessException("批量智能删除失败：" + e.getMessage());
        }
    }
}
