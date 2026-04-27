package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.VisionArchiveImportDTO;
import com.swpu.myopia_management.model.dto.VisionArchiveQueryDTO;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.Student;
import com.swpu.myopia_management.model.entity.VisionArchive;
import com.swpu.myopia_management.model.entity.VisionExamination;
import com.swpu.myopia_management.model.vo.VisionArchiveVO;

import java.util.List;

/**
 * 视光档案服务接口
 */
public interface VisionArchiveService extends IService<VisionArchive> {


}