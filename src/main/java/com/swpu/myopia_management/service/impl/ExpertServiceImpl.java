package com.swpu.myopia_management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.ExpertMapper;
import com.swpu.myopia_management.model.dto.ExpertCreateDTO;
import com.swpu.myopia_management.model.dto.ExpertQueryDTO;
import com.swpu.myopia_management.model.dto.ExpertUpdateDTO;
import com.swpu.myopia_management.model.entity.Expert;
import com.swpu.myopia_management.model.vo.ExpertVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.service.ExpertService;
import com.swpu.myopia_management.util.RegionUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 专家风采服务实现类
 */
@Service
@Slf4j
public class ExpertServiceImpl extends ServiceImpl<ExpertMapper, Expert> implements ExpertService {

    @Resource
    private RedisService redisService;

    @Resource
    private FileStorageService fileStorageService;

    @Value("${dromara.x-file-storage.default-platform}")
    private String platform;

    @Override
    @Transactional
    public String createExpert(ExpertCreateDTO createDTO) {
        // 检查姓名是否重复
        LambdaQueryWrapper<Expert> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Expert::getName, createDTO.getName());
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException("专家姓名已存在");
        }

        Expert expert = new Expert();
        BeanUtils.copyProperties(createDTO, expert);
        


        this.save(expert);
        
        log.info("创建专家风采成功：name={}, title={}", createDTO.getName(), createDTO.getTitle());
        return expert.getId();
    }

    @Override
    @Transactional
    public String updateExpert(ExpertUpdateDTO updateDTO) {
        Expert expert = this.getById(updateDTO.getId());
        if (expert == null) {
            throw new BusinessException("专家不存在");
        }

        // 检查姓名是否重复（排除自己）
        if (StringUtils.hasText(updateDTO.getName())) {
            LambdaQueryWrapper<Expert> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Expert::getName, updateDTO.getName())
                       .ne(Expert::getId, updateDTO.getId());
            if (this.count(queryWrapper) > 0) {
                throw new BusinessException("专家姓名已存在");
            }
        }

        BeanUtils.copyProperties(updateDTO, expert, "id");


        this.updateById(expert);
        
        log.info("更新专家风采成功：id={}", updateDTO.getId());
        return "专家信息更新成功";
    }

    @Override
    @Transactional
    public String deleteExpert(String expertId) {
        Expert expert = this.getById(expertId);
        if (expert == null) {
            throw new BusinessException("专家不存在");
        }

        this.removeById(expertId);
        
        log.info("删除专家风采成功：id={}", expertId);
        return "专家信息已删除";
    }

    @Override
    @Transactional
    public String batchDeleteExperts(java.util.List<String> expertIds) {
        if (expertIds == null || expertIds.isEmpty()) {
            throw new BusinessException("专家ID列表不能为空");
        }

        log.info("批量删除专家请求，数量：{}", expertIds.size());
        
        // 1. 批量查询所有专家
        List<Expert> experts = this.listByIds(expertIds);
        if (experts.isEmpty()) {
            return "批量删除失败，所有专家ID均不存在";
        }
        
        // 2. 找出存在的和不存在的ID
        java.util.Set<String> existingIds = experts.stream()
                .map(Expert::getId)
                .collect(java.util.stream.Collectors.toSet());
        
        int failCount = 0;
        StringBuilder errorMsg = new StringBuilder();
        
        for (String expertId : expertIds) {
            if (!existingIds.contains(expertId)) {
                failCount++;
                errorMsg.append(String.format("专家ID %s 不存在；", expertId));
            }
        }
        
        // 3. 批量删除
        int successCount = 0;
        if (!existingIds.isEmpty()) {
            boolean result = this.removeByIds(existingIds);
            if (result) {
                successCount = existingIds.size();
                log.info("批量删除专家成功，数量：{}", successCount);
            }
        }
        
        // 4. 构建返回消息
        String resultMsg;
        if (failCount == 0) {
            resultMsg = String.format("批量删除成功，共删除 %d 个专家", successCount);
        } else if (successCount == 0) {
            resultMsg = String.format("批量删除失败，共 %d 个专家删除失败。错误信息：%s", failCount, errorMsg.toString());
        } else {
            resultMsg = String.format("批量删除完成，成功 %d 个，失败 %d 个。错误信息：%s", successCount, failCount, errorMsg.toString());
        }
        
        log.info(resultMsg);
        return resultMsg;
    }

    @Override
    public IPage<ExpertVO> getExpertPage(ExpertQueryDTO queryDTO) {
        Page<Expert> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<Expert> queryWrapper = new LambdaQueryWrapper<>();
        
        // 模糊查询姓名
        if (StringUtils.hasText(queryDTO.getName())) {
            queryWrapper.like(Expert::getName, queryDTO.getName());
        }
        
        // 模糊查询职称
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(Expert::getTitle, queryDTO.getTitle());
        }
        
        // 根据区域代码判断是省还是市（假设省代码后缀为"0000"，市代码后四位不为"0000"）
        if (StringUtils.hasText(queryDTO.getAreaCode())) {
            String areaCode = queryDTO.getAreaCode();
            if (areaCode.endsWith("0000")) {
                // 如果是省级代码，查询该省下所有市的专家（模糊匹配以该省代码开头）
                queryWrapper.like(Expert::getAreaCode, areaCode.substring(0, 2));
            } else {
                // 如果是市级代码，精确匹配
                queryWrapper.eq(Expert::getAreaCode, areaCode);
            }
        }
        
        // 状态查询
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Expert::getStatus, queryDTO.getStatus());
        }
        
        // 排序
        String orderBy = queryDTO.getOrderBy();
        String orderDirection = queryDTO.getOrderDirection();
        if ("sort_order".equals(orderBy)) {
            queryWrapper.orderBy(true, "desc".equals(orderDirection), Expert::getSortOrder);
        } else if ("created_at".equals(orderBy)) {
            queryWrapper.orderBy(true, "desc".equals(orderDirection), Expert::getCreatedAt);
        } else {
            queryWrapper.orderByDesc(Expert::getSortOrder);
        }

        IPage<Expert> expertPage = this.page(page, queryWrapper);
        
        // 转换为 VO
        Page<ExpertVO> voPage = new Page<>(expertPage.getCurrent(), expertPage.getSize(), expertPage.getTotal());
        List<ExpertVO> voList = expertPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    public ExpertVO getExpertById(String expertId) {
        Expert expert = this.getById(expertId);
        if (expert == null) {
            throw new BusinessException("专家不存在");
        }
        
        return convertToVO(expert);
    }

    /**
     * 转换为 VO 对象
     */
    private ExpertVO convertToVO(Expert expert) {
        ExpertVO vo = new ExpertVO();
        BeanUtils.copyProperties(expert, vo);
        
        // 处理状态描述
        if (expert.getStatus() != null) {
            vo.setStatusDesc(expert.getStatus() == 1 ? "显示" : "隐藏");
        }
        
        // 查询区域名称 - 新版分省市字段
        if (StringUtils.hasText(expert.getAreaCode())) {
            String[] regionNames = RegionUtil.getProvinceAndCityNames(expert.getAreaCode());
            vo.setProvinceName(regionNames[0]);
            vo.setCityName(regionNames[1]);
            // 保留旧字段的兼容性
            vo.setAreaName(RegionUtil.getRegionName(expert.getAreaCode()));
        }
        
        return vo;
    }



    @Override
    public FileInfo uploadImageForExpert(MultipartFile image, String id) {
        FileInfo fileInfo = fileStorageService.of(image)
                .setPlatform(platform)
                .setPath("expert/")
                .upload();
        this.update(new UpdateWrapper<Expert>().set("image_url", fileInfo.getUrl()).eq("id", id));
        log.info("专家图片上传成功：url={}", fileInfo.getUrl());
        return fileInfo;
    }
}
