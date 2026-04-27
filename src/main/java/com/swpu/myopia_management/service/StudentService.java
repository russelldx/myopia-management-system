package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.StudentAdminCreateDTO;
import com.swpu.myopia_management.model.dto.StudentAdminUpdateDTO;
import com.swpu.myopia_management.model.dto.StudentCreateDTO;
import com.swpu.myopia_management.model.dto.StudentQueryDTO;
import com.swpu.myopia_management.model.dto.StudentUpdateDTO;
import com.swpu.myopia_management.model.entity.Parent;
import com.swpu.myopia_management.model.entity.Student;
import com.swpu.myopia_management.model.vo.StudentVO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 学生基本信息表服务接口
 */
public interface StudentService extends IService<Student> {


    /**
     * 创建并绑定学生
     * @param createDTO 创建学生DTO
     * @return 创建结果
     */
    String createAndBindStudent(StudentCreateDTO createDTO);

    /**
     * 获取学生信息
     *
     * @param id 学生ID
     * @return 学生信息
     */
    StudentVO getStudentInfo(String id);

    /**
     * 获取所有绑定的学生列表
     * @return 学生列表
     */
    List<StudentVO> getStudentList();

    /**
     * 切换当前学生
     * @param id 学生ID
     * @return 切换结果
     */
    String switchStudent(String id);
    
    /**
     * 初始化家长会话中的学生信息
     * @param parent 家长对象
     * @return 学生信息
     */
    StudentVO initParentStudentSession(Parent parent);
    
    /**
     * 更新家长当前学生ID
     * @param parentId 家长ID
     * @param studentId 学生ID
     */
    void updateParentCurrentStudent(String parentId, String studentId);
    
    /**
     * 更新当前学生信息（只能修改会话中的当前学生）
     * @param studentUpdateDTO 学生信息更新DTO
     * @return 更新结果
     */
    String updateCurrentStudentInfo(@Valid StudentUpdateDTO studentUpdateDTO);

    /**
     * 批量导入学生信息
     * @param file Excel文件
     * @return 导入结果
     */
    String importStudents(MultipartFile file);

    /**
     * 分页查询学生信息（管理员端）
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    IPage<StudentVO> pageStudents(StudentQueryDTO queryDTO);
    
    /**
     * 下载学生信息导入模板
     * @param response HttpServletResponse 响应对象
     */
    void downloadImportTemplate(HttpServletResponse response);
    
    /**
     * 管理员手动新增学生信息（包含初筛视力数据）
     * @param createDTO 学生创建 DTO（管理员端）
     * @return 创建结果
     */
    String createStudent(StudentAdminCreateDTO createDTO);
    
    /**
     * 管理员修改学生信息（包含初筛视力数据）
     * @param updateDTO 学生更新 DTO（管理员端）
     * @return 更新结果
     */
    String updateStudent(StudentAdminUpdateDTO updateDTO);

    /**
     * 管理员删除学生信息
     * @param studentId 学生 ID
     * @return 删除结果
     */
    String deleteStudent(String studentId);

    /**
     * 批量删除学生信息
     * @param studentIds 学生 ID列表
     * @return 删除结果
     */
    String batchDeleteStudents(java.util.List<String> studentIds);

    StudentVO getCurrentStudentInfo();
}
