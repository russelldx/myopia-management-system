package com.swpu.myopia_management.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.StudentExcelImportDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel工具类
 */
@Slf4j
public class ExcelUtil {
    
    /**
     * 读取学生信息Excel文件
     * @param file Excel文件
     * @return 学生信息列表
     */
    public static List<StudentExcelImportDTO> readStudentExcel(MultipartFile file) {
        try {
            InputStream inputStream = file.getInputStream();
            List<StudentExcelImportDTO> studentList = new ArrayList<>();
            
            EasyExcel.read(inputStream, StudentExcelImportDTO.class, new PageReadListener<StudentExcelImportDTO>(dataList -> {
                studentList.addAll(dataList);
            })).sheet().doRead();
            
            log.info("Excel文件读取成功，共读取{}条学生记录", studentList.size());
            return studentList;
            
        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            throw new BusinessException("读取Excel文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证Excel数据
     * @param studentList 学生数据列表
     * @return 验证结果
     */
    public static List<String> validateStudentData(List<StudentExcelImportDTO> studentList) {
        List<String> errors = new ArrayList<>();
        
        if (studentList == null || studentList.isEmpty()) {
            errors.add("Excel文件中没有数据");
            return errors;
        }
        
        for (int i = 0; i < studentList.size(); i++) {
            StudentExcelImportDTO student = studentList.get(i);
            int rowNum = i + 2; // Excel行号从1开始，加上标题行

            // 判断是否为初筛数据
            boolean isScreeningData = (student.getLeftBareVision() != null) ||
                                    (student.getRightBareVision() != null) ||
                                    (student.getLeftSphere() != null) ||
                                    (student.getRightSphere() != null);
            
            // 基本必填字段验证
            if (student.getName() == null || student.getName().trim().isEmpty()) {
                errors.add("第" + rowNum + "行: 姓名不能为空");
            }
            
            if (student.getGender() == null || student.getGender().trim().isEmpty()) {
                errors.add("第" + rowNum + "行: 性别不能为空");
            }

            
            if (student.getPhone() == null || student.getPhone().trim().isEmpty()) {
                errors.add("第" + rowNum + "行: 手机号不能为空");
            }
            
            // 手机号格式验证
            if (student.getPhone() != null && !isValidPhone(student.getPhone())) {
                errors.add("第" + rowNum + "行: 手机号格式不正确");
            }
            
            // 身份证号验证（非必填，但如果填写需要验证格式）
            if (student.getIdCard() != null && !student.getIdCard().trim().isEmpty() && 
                !isValidIdCard(student.getIdCard())) {
                errors.add("第" + rowNum + "行: 身份证号格式不正确");
            }
            
            // 初筛数据特有验证
            if (isScreeningData) {
                validateScreeningFields(student, rowNum, errors);
            }
        }
        
        return errors;
    }
    
    /**
     * 验证手机号格式
     */
    private static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^1[3-9]\\d{9}$");
    }
    
    /**
     * 验证初筛特有字段
     */
    private static void validateScreeningFields(StudentExcelImportDTO student, int rowNum, List<String> errors) {
        // 对于BigDecimal和Integer字段，只需要检查是否为null即可
        // Excel导入时，空单元格会被解析为null，所以不需要额外的格式验证
        // EasyExcel会自动处理数字类型的转换，如果格式不正确会在读取时报错
    }
    
    /**
     * 验证身份证号格式
     */
    private static boolean isValidIdCard(String idCard) {
        return idCard != null && idCard.matches("^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$");
    }
}