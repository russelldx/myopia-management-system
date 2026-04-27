package com.swpu.myopia_management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.mapper.VisionArchiveMapper;
import com.swpu.myopia_management.model.dto.VisionArchiveImportDTO;
import com.swpu.myopia_management.model.dto.VisionArchiveQueryDTO;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.Student;
import com.swpu.myopia_management.model.entity.VisionArchive;
import com.swpu.myopia_management.model.vo.VisionArchiveVO;
import com.swpu.myopia_management.service.PatientService;
import com.swpu.myopia_management.service.StudentService;
import com.swpu.myopia_management.service.VisionArchiveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 视力档案主表服务实现类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class VisionArchiveServiceImpl extends ServiceImpl<VisionArchiveMapper, VisionArchive> 
        implements VisionArchiveService {


}