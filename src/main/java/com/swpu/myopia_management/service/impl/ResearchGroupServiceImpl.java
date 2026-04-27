package com.swpu.myopia_management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.ResearchGroupDTO;
import com.swpu.myopia_management.model.entity.ResearchGroup;
import com.swpu.myopia_management.model.vo.ResearchGroupVO;
import com.swpu.myopia_management.service.ResearchGroupService;
import com.swpu.myopia_management.util.JsonFileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 研究分组服务实现
 */
@Slf4j
@Service
public class ResearchGroupServiceImpl implements ResearchGroupService {
    
    private static final String FILE_NAME = "research_groups";
    
    private final JsonFileUtil jsonFileUtil;
    
    public ResearchGroupServiceImpl(JsonFileUtil jsonFileUtil) {
        this.jsonFileUtil = jsonFileUtil;
    }
    
    @Override
    public List<ResearchGroupVO> getAllGroups() {
        log.info("获取所有研究分组");
        List<ResearchGroup> groups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
        
        // 按名称排序
        return groups.stream()
                .sorted(Comparator.comparing(ResearchGroup::getName))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ResearchGroupVO> pageGroups(Integer pageNum, Integer pageSize) {
        log.info("分页查询研究分组，pageNum={}, pageSize={}", pageNum, pageSize);
        
        // 从 JSON 文件获取所有数据
        List<ResearchGroup> allGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
        
        // 按名称排序
        List<ResearchGroup> sortedGroups = allGroups.stream()
                .sorted(Comparator.comparing(ResearchGroup::getName))
                .collect(Collectors.toList());
        
        // 计算总数
        long total = sortedGroups.size();
        
        // 计算起始索引和结束索引
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, sortedGroups.size());
        
        // 边界检查
        if (fromIndex >= sortedGroups.size()) {
            // 如果起始索引超出范围，返回空列表
            Page<ResearchGroupVO> emptyPage = new Page<>(pageNum, pageSize, total);
            emptyPage.setRecords(List.of());
            return emptyPage;
        }
        
        // 截取当前页的数据
        List<ResearchGroup> pageGroups = sortedGroups.subList(fromIndex, toIndex);
        
        // 转换为 VO
        List<ResearchGroupVO> voList = pageGroups.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构建分页对象
        Page<ResearchGroupVO> resultPage = new Page<>(pageNum, pageSize, total);
        resultPage.setRecords(voList);
        
        log.info("分页查询结果：total={}, current={}, size={}, records={}", 
                total, pageNum, pageSize, voList.size());
        
        return resultPage;
    }
    
    @Override
    public String createGroup(ResearchGroupDTO dto) {
        log.info("创建研究分组：{}", dto.getName());
        
        // 检查名称是否已存在
        List<ResearchGroup> existingGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
        boolean exists = existingGroups.stream()
                .anyMatch(g -> dto.getName().equals(g.getName()));
        
        if (exists) {
            throw new BusinessException("分组名称已存在：" + dto.getName());
        }
        
        String id = jsonFileUtil.generateId();
        ResearchGroup group = new ResearchGroup();
        group.setId(id);
        group.setName(dto.getName());
        
        jsonFileUtil.save(FILE_NAME, group);
        
        log.info("研究分组创建成功，id: {}, name: {}", id, group.getName());
        return id;
    }
    
    @Override
    public void updateGroup(ResearchGroupDTO dto) {
        log.info("更新研究分组：{}", dto.getId());
        
        if (StrUtil.isBlank(dto.getId())) {
            throw new BusinessException("分组 ID 不能为空");
        }
        
        // 检查分组是否存在
        ResearchGroup existingGroup = jsonFileUtil.getById(FILE_NAME, dto.getId(), ResearchGroup.class);
        if (existingGroup == null) {
            throw new BusinessException("研究分组不存在");
        }
        
        // 如果修改了名称，检查新名称是否已被其他分组使用
        if (!dto.getName().equals(existingGroup.getName())) {
            List<ResearchGroup> allGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
            boolean exists = allGroups.stream()
                    .anyMatch(g -> dto.getName().equals(g.getName()) && !dto.getId().equals(g.getId()));
            
            if (exists) {
                throw new BusinessException("分组名称已存在：" + dto.getName());
            }
        }
        
        ResearchGroup group = new ResearchGroup();
        group.setId(dto.getId());
        group.setName(dto.getName());
        
        jsonFileUtil.save(FILE_NAME, group);
        
        log.info("研究分组更新成功，id: {}, name: {}", dto.getId(), dto.getName());
    }
    
    @Override
    public void deleteGroup(String id) {
        log.info("删除研究分组：{}", id);
        
        boolean deleted = jsonFileUtil.delete(FILE_NAME, id);
        
        if (!deleted) {
            throw new BusinessException("研究分组不存在");
        }
        
        log.info("研究分组删除成功，id: {}", id);
    }
    
    /**
     * 转换为 VO
     */
    private ResearchGroupVO convertToVO(ResearchGroup group) {
        return new ResearchGroupVO(group.getId(), group.getName());
    }
}
