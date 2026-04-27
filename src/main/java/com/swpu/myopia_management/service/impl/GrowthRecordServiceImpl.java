package com.swpu.myopia_management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.mapper.GrowthRecordMapper;
import com.swpu.myopia_management.model.entity.GrowthRecord;
import com.swpu.myopia_management.model.vo.AxialLengthDataPointVO;
import com.swpu.myopia_management.service.GrowthRecordService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 生长发育记录表服务实现类
 */
@Service
public class GrowthRecordServiceImpl extends ServiceImpl<GrowthRecordMapper, GrowthRecord> implements GrowthRecordService {


    @Override
   public List<AxialLengthDataPointVO> getAxialLengthChartData(String patientId) {
        // 查询 growth_record 表中的眼轴数据
        LambdaQueryWrapper<GrowthRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GrowthRecord::getPatientId, patientId)
                .orderByAsc(GrowthRecord::getRecordDate);
        
        List<GrowthRecord> growthRecords = this.list(wrapper);
        if (growthRecords == null || growthRecords.isEmpty()) {
            return new ArrayList<>();
        }
        List<AxialLengthDataPointVO> result = new ArrayList<>();
        GrowthRecord previousRecord = null;
        for (GrowthRecord record : growthRecords) {
            AxialLengthDataPointVO dataPoint = new AxialLengthDataPointVO();
            dataPoint.setId(record.getId());
            dataPoint.setRecordDate(record.getRecordDate());
            dataPoint.setOdAxialLength(record.getOdAxialLength());
            dataPoint.setOsAxialLength(record.getOsAxialLength());
            dataPoint.setDetails(record.getDetails());
            
            // 计算变化量：当前值 - 上次值
            if (previousRecord != null) {
                if (record.getOdAxialLength() != null && previousRecord.getOdAxialLength() != null) {
                    dataPoint.setOdAxialChange(
                        record.getOdAxialLength().subtract(previousRecord.getOdAxialLength())
                    );
                }
                if (record.getOsAxialLength() != null && previousRecord.getOsAxialLength() != null) {
                    dataPoint.setOsAxialChange(
                        record.getOsAxialLength().subtract(previousRecord.getOsAxialLength())
                    );
                }
            }
            
            result.add(dataPoint);
            previousRecord = record;
        }

        return result;
    }
}
