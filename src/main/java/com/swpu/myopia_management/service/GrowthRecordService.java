package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.GrowthRecord;
import com.swpu.myopia_management.model.vo.AxialLengthDataPointVO;

import java.util.List;

/**
 * 生长发育记录表服务接口
 */
public interface GrowthRecordService extends IService<GrowthRecord> {

    /**
     * 查询患者的眼轴记录折线图数据
     * @param patientId 患者 ID
     * @return 眼轴记录数据点列表
     */
   List<AxialLengthDataPointVO> getAxialLengthChartData(String patientId);
}