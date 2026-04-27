package com.swpu.myopia_management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.WechatQrcodeMapper;
import com.swpu.myopia_management.model.dto.WechatQrcodeDTO;
import com.swpu.myopia_management.model.entity.WechatQrcode;
import com.swpu.myopia_management.model.vo.WechatQrcodeVO;
import com.swpu.myopia_management.service.WechatQrcodeService;
import com.swpu.myopia_management.util.RegionUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 咨询企微二维码服务实现类
 */
@Slf4j
@Service
public class WechatQrcodeServiceImpl implements WechatQrcodeService {
    
    @Resource
    private WechatQrcodeMapper wechatQrcodeMapper;
    
    @Override
    public Page<WechatQrcodeVO> pageList(Integer pageNum, Integer pageSize, String areaCode) {
        log.info("分页查询企微二维码，pageNum={}, pageSize={}, areaCode={}", pageNum, pageSize, areaCode);
        
        Page<WechatQrcode> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WechatQrcode> wrapper = new LambdaQueryWrapper<>();
        
        // 区域代码过滤（使用 LIKE 查询包含该区域代码的记录）
        if (StrUtil.isNotBlank(areaCode)) {
            wrapper.and(w -> w
                .like(WechatQrcode::getAreaCodes, "," + areaCode + ",")
                .or()
                .like(WechatQrcode::getAreaCodes, areaCode + ",")
                .or()
                .like(WechatQrcode::getAreaCodes, "," + areaCode)
                .or()
                .eq(WechatQrcode::getAreaCodes, areaCode)
            );
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(WechatQrcode::getCreateTime);
        
        Page<WechatQrcode> resultPage = wechatQrcodeMapper.selectPage(page, wrapper);
        
        // 转换为 VO
        Page<WechatQrcodeVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));
        return voPage;
    }
    
    @Override
    public List<WechatQrcodeVO> getAllEnabled() {
        log.info("获取所有启用的企微二维码");
        
        LambdaQueryWrapper<WechatQrcode> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(WechatQrcode::getCreateTime);
        
        List<WechatQrcode> list = wechatQrcodeMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public WechatQrcodeVO getById(String id) {
        log.info("根据 ID 获取二维码详情，id={}", id);
        
        WechatQrcode qrcode = wechatQrcodeMapper.selectById(id);
        return convertToVO(qrcode);
    }
    
    @Override
    public WechatQrcodeVO getByAreaCode(String areaCode) {
        log.info("根据区域代码获取二维码，areaCode={}", areaCode);
        
        if (StrUtil.isBlank(areaCode)) {
            //采用北京二维码
            areaCode = "110000";
        }
        
        // 查询所有二维码，查找包含该区域代码的记录
        LambdaQueryWrapper<WechatQrcode> wrapper = new LambdaQueryWrapper<>();
        
        List<WechatQrcode> list = wechatQrcodeMapper.selectList(wrapper);
        for (WechatQrcode qrcode : list) {
            if (qrcode.getAreaCodes() != null) {
                String[] codes = qrcode.getAreaCodes().split(",");
                for (String code : codes) {
                    if (code.trim().equals(areaCode)) {
                        return convertToVO(qrcode);
                    }
                }
            }
        }
        
        return null;
    }
    
    @Override
    public boolean existsByAreaCode(String areaCode, String excludeId) {
        log.info("检查区域代码是否已存在，areaCode={}, excludeId={}", areaCode, excludeId);
        
        if (StrUtil.isBlank(areaCode)) {
            return false;
        }
        
        // 查询所有二维码，查找包含该区域代码的记录
        LambdaQueryWrapper<WechatQrcode> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(excludeId)) {
            wrapper.ne(WechatQrcode::getId, excludeId);
        }
        
        List<WechatQrcode> list = wechatQrcodeMapper.selectList(wrapper);
        for (WechatQrcode qrcode : list) {
            if (qrcode.getAreaCodes() != null) {
                String[] codes = qrcode.getAreaCodes().split(",");
                for (String code : codes) {
                    if (code.trim().equals(areaCode)) {
                        if (StrUtil.isBlank(excludeId) || !qrcode.getId().equals(excludeId)) {
                            return true;
                        }
                    }
                }
            }
        }
        
        return false;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(WechatQrcodeDTO dto) {
        log.info("创建企微二维码，areaCodes={}", dto.getAreaCodes());
        
        // 检查区域代码是否已存在
        for (String areaCode : dto.getAreaCodes()) {
            if (existsByAreaCode(areaCode.trim(), null)) {
                throw new BusinessException("区域代码【" + areaCode.trim() + "】已存在二维码配置");
            }
        }
        
        WechatQrcode qrcode = new WechatQrcode();
        qrcode.setQrcodeUrl(dto.getQrcodeUrl());
        // 将 List 转换为逗号分隔的字符串存储到数据库
        qrcode.setAreaCodes(String.join(",", dto.getAreaCodes()));
        
        // 区域名称自动从工具类中获取
            StringBuilder namesBuilder = new StringBuilder();
            List<String> codes = dto.getAreaCodes();
            for (int i = 0; i < codes.size(); i++) {
                RegionUtil.RegionInfo region = RegionUtil.getByCode(codes.get(i).trim());
                if (region != null) {
                    namesBuilder.append(region.getFullName());
                } else {
                    namesBuilder.append("未知区域");
                }
                if (i < codes.size() - 1) {
                    namesBuilder.append(",");
                }
            }
            qrcode.setAreaNames(namesBuilder.toString());
        qrcode.setCreateTime(LocalDateTime.now());
        qrcode.setUpdateTime(LocalDateTime.now());
        wechatQrcodeMapper.insert(qrcode);
        
        log.info("企微二维码创建成功，id={}", qrcode.getId());
        return qrcode.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WechatQrcodeDTO dto) {
        log.info("更新企微二维码，id={}", dto.getId());
        
        if (StrUtil.isBlank(dto.getId())) {
            throw new BusinessException("ID 不能为空");
        }
        
        WechatQrcode exist = wechatQrcodeMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException("二维码不存在");
        }
        
        // 如果修改了区域代码，检查是否重复
        if (!exist.getAreaCodes().equals(String.join(",", dto.getAreaCodes()))) {
            for (String areaCode : dto.getAreaCodes()) {
                if (existsByAreaCode(areaCode.trim(), dto.getId())) {
                    throw new BusinessException("区域代码【" + areaCode.trim() + "】已存在二维码配置");
                }
            }
        }
        
        exist.setQrcodeUrl(dto.getQrcodeUrl());
        // 将 List 转换为逗号分隔的字符串存储到数据库
        exist.setAreaCodes(String.join(",", dto.getAreaCodes()));
        
        // 区域名称自动从工具类中获取
            StringBuilder namesBuilder = new StringBuilder();
            List<String> codes = dto.getAreaCodes();
            for (int i = 0; i < codes.size(); i++) {
                RegionUtil.RegionInfo region = RegionUtil.getByCode(codes.get(i).trim());
                if (region != null) {
                    namesBuilder.append(region.getFullName());
                } else {
                    namesBuilder.append("未知区域");
                }
                if (i < codes.size() - 1) {
                    namesBuilder.append(",");
                }
            }
            exist.setAreaNames(namesBuilder.toString());
        exist.setUpdateTime(LocalDateTime.now());
        
        wechatQrcodeMapper.updateById(exist);
        
        log.info("企微二维码更新成功，id={}", dto.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        log.info("删除企微二维码，id={}", id);
        
        WechatQrcode exist = wechatQrcodeMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("二维码不存在");
        }
        
        wechatQrcodeMapper.deleteById(id);
        
        log.info("企微二维码删除成功，id={}", id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<String> ids) {
        log.info("批量删除企微二维码，ids={}", ids);
        
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("ID 列表不能为空");
        }
        
        for (String id : ids) {
            WechatQrcode exist = wechatQrcodeMapper.selectById(id);
            if (exist != null) {
                wechatQrcodeMapper.deleteById(id);
            }
        }
        
        log.info("企微二维码批量删除成功，删除数量={}", ids.size());
    }
    
    /**
     * 转换为 VO
     */
    private WechatQrcodeVO convertToVO(WechatQrcode qrcode) {
        if (qrcode == null) {
            return null;
        }
        
        WechatQrcodeVO vo = new WechatQrcodeVO();
        vo.setId(qrcode.getId());
        vo.setQrcodeUrl(qrcode.getQrcodeUrl());
        // 将数据库的逗号分隔字符串转换为 List
        vo.setAreaCodes(qrcode.getAreaCodes() != null ? 
            java.util.Arrays.asList(qrcode.getAreaCodes().split(",")) : null);
        vo.setAreaNames(qrcode.getAreaNames() != null ? 
            java.util.Arrays.asList(qrcode.getAreaNames().split(",")) : null);
        vo.setCreateTime(qrcode.getCreateTime());
        vo.setUpdateTime(qrcode.getUpdateTime());
        
        return vo;
    }
}
