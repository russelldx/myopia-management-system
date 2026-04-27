package com.swpu.myopia_management.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.mapper.PatientResearchGroupMapper;
import com.swpu.myopia_management.model.dto.PatientResearchGroupDTO;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.PatientResearchGroup;
import com.swpu.myopia_management.model.entity.ResearchGroup;
import com.swpu.myopia_management.model.vo.PatientResearchGroupsVO;
import com.swpu.myopia_management.service.IWeChatNotificationService;
import com.swpu.myopia_management.service.MessageService;
import com.swpu.myopia_management.service.PatientResearchGroupService;
import com.swpu.myopia_management.util.JsonFileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者研究分组服务实现类
 */
@Slf4j
@Service
public class PatientResearchGroupServiceImpl implements PatientResearchGroupService {
    
    private static final String FILE_NAME = "research_groups";
    
    private final PatientResearchGroupMapper patientResearchGroupMapper;
    private final JsonFileUtil jsonFileUtil;
    private final PatientMapper patientMapper;
    private final ApplicationContext applicationContext;
    private final MessageService messageService;
    
    public PatientResearchGroupServiceImpl(PatientResearchGroupMapper patientResearchGroupMapper, 
                                          JsonFileUtil jsonFileUtil,
                                          PatientMapper patientMapper,
                                          ApplicationContext applicationContext,
                                          MessageService messageService) {
        this.patientResearchGroupMapper = patientResearchGroupMapper;
        this.jsonFileUtil = jsonFileUtil;
        this.patientMapper = patientMapper;
        this.applicationContext = applicationContext;
        this.messageService = messageService;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePatientResearchGroups(PatientResearchGroupDTO dto) {
        log.info("更新患者研究分组，患者ID: {}, 分组IDs: {}", dto.getPatientId(), dto.getResearchGroupIds());
        
        // 验证研究分组ID是否有效
        if (CollUtil.isNotEmpty(dto.getResearchGroupIds())) {
            List<ResearchGroup> allGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
            Set<String> validGroupIds = allGroups.stream()
                    .map(ResearchGroup::getId)
                    .collect(Collectors.toSet());
            
            for (String groupId : dto.getResearchGroupIds()) {
                if (!validGroupIds.contains(groupId)) {
                    throw new BusinessException("研究分组不存在: " + groupId);
                }
            }
        }
        
        // 删除该患者的所有现有研究分组关联
        LambdaQueryWrapper<PatientResearchGroup> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PatientResearchGroup::getPatientId, dto.getPatientId());
        patientResearchGroupMapper.delete(deleteWrapper);
        log.info("已清除患者 {} 的原有研究分组关联", dto.getPatientId());
        
        // 添加新的研究分组关联
        if (CollUtil.isNotEmpty(dto.getResearchGroupIds())) {
            List<PatientResearchGroup> relations = dto.getResearchGroupIds().stream()
                    .map(groupId -> {
                        PatientResearchGroup relation = new PatientResearchGroup();
                        relation.setPatientId(dto.getPatientId());
                        relation.setResearchGroupId(groupId);
                        return relation;
                    })
                    .collect(Collectors.toList());
            
            // 批量插入
            for (PatientResearchGroup relation : relations) {
                patientResearchGroupMapper.insert(relation);
            }
            log.info("为患者 {} 添加了 {} 个研究分组关联", dto.getPatientId(), relations.size());
            
            // 事务提交后异步发送进组通知
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendJoinGroupNotifications(dto.getPatientId(), dto.getResearchGroupIds());
                }
            });
        }
    }
    
    @Override
    public PatientResearchGroupsVO getPatientResearchGroups(String patientId) {
        log.info("查询患者研究分组，患者ID: {}", patientId);
        
        // 查询研究分组ID列表
        List<String> groupIds = patientResearchGroupMapper.selectResearchGroupIdsByPatientId(patientId);
        
        // 获取所有研究分组配置
        List<ResearchGroup> allGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
        Map<String, String> groupNameMap = allGroups.stream()
                .collect(Collectors.toMap(ResearchGroup::getId, ResearchGroup::getName));
        
        // 转换为名称列表
        List<String> groupNames = groupIds.stream()
                .map(groupNameMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        PatientResearchGroupsVO vo = new PatientResearchGroupsVO();
        vo.setPatientId(patientId);
        vo.setResearchGroupIds(groupIds);
        vo.setResearchGroupNames(groupNames);
        
        return vo;
    }
    
    @Override
    public List<String> getPatientIdsByResearchGroupId(String researchGroupId) {
        log.info("根据研究分组ID查询患者列表，分组ID: {}", researchGroupId);
        return patientResearchGroupMapper.selectPatientIdsByResearchGroupId(researchGroupId);
    }
    
    @Override
    public Map<String, List<String>> batchGetResearchGroupIds(List<String> patientIds) {
        if (CollUtil.isEmpty(patientIds)) {
            return Collections.emptyMap();
        }
        
        log.info("批量查询患者研究分组，患者数量: {}", patientIds.size());
        
        // 查询所有关联记录
        LambdaQueryWrapper<PatientResearchGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(PatientResearchGroup::getPatientId, patientIds);
        List<PatientResearchGroup> relations = patientResearchGroupMapper.selectList(queryWrapper);
        
        // 按患者ID分组
        return relations.stream()
                .collect(Collectors.groupingBy(
                        PatientResearchGroup::getPatientId,
                        Collectors.mapping(PatientResearchGroup::getResearchGroupId, Collectors.toList())
                ));
    }
    
    /**
     * 异步发送进组通知
     * @param patientId 患者ID
     * @param groupIds 研究分组ID列表
     */
    @Async
    void sendJoinGroupNotifications(String patientId, List<String> groupIds) {
        try {
            // 获取患者信息
            Patient patient = patientMapper.selectById(patientId);
            if (patient == null) {
                log.warn("患者不存在，无法发送进组通知，patientId={}", patientId);
                return;
            }
            
            // 获取所有研究分组配置
            List<ResearchGroup> allGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
            Map<String, String> groupNameMap = allGroups.stream()
                    .collect(Collectors.toMap(ResearchGroup::getId, ResearchGroup::getName));
            
            // 获取分组名称列表
            List<String> groupNames = groupIds.stream()
                    .map(groupNameMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            
            if (groupNames.isEmpty()) {
                log.warn("未找到有效的研究分组名称，patientId={}, groupIds={}", patientId, groupIds);
                return;
            }
            
            // 拼接分组名称
            String groupNameStr = String.join("、", groupNames);
            
            // 发送站内通知
            try {
                // 获取家长手机号
                com.swpu.myopia_management.model.entity.Parent parent = 
                    applicationContext.getBean(com.swpu.myopia_management.mapper.ParentMapper.class)
                        .selectById(patient.getParentId());
                if (parent != null && StrUtil.isNotBlank(parent.getPhone())) {
                    String inAppTitle = "进组通知";
                    String inAppContent = "患者【" + patient.getName() + "】已成功加入研究分组【" + groupNameStr + "】\n请按照分组要求完成后续检查和治疗";
                    messageService.sendInAppNotification(parent.getPhone(), inAppTitle, inAppContent);
                    log.info("进组站内通知发送成功，patientId={}, parentPhone={}", patientId, parent.getPhone());
                }
            } catch (Exception e) {
                log.error("发送进组站内通知失败，patientId={}", patientId, e);
            }
            
            log.info("进组通知发送完成，patientId={}, groups={}", patientId, groupNameStr);
        } catch (Exception e) {
            log.error("发送进组通知失败，patientId={}", patientId, e);
            // 不抛出异常，避免影响主流程
        }
    }
}
