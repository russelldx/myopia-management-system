package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 仪表盘统计数据 VO
 */
@Data
@Schema(description = "仪表盘统计数据")
public class DashboardStatisticsVO {
    
    @Schema(description = "总用户数")
    private Long totalUsers;
    
    @Schema(description = "用户按身份分类统计")
    private UserIdentityStatistics userIdentityStats;
    
    @Schema(description = "总机构数")
    private Long totalInstitutions;
    
    @Schema(description = "机构按类型分类统计")
    private InstitutionTypeStatistics institutionTypeStats;
    
    @Schema(description = "服务学生数")
    private Long totalStudents;
    
    @Schema(description = "学生按省份分类统计")
    private List<StudentProvinceStatistics> studentProvinceStats;
    
    @Schema(description = "总预约人次")
    private Long totalAppointments;
    
    @Schema(description = "预约按状态分类统计")
    private AppointmentStatusStatistics appointmentStatusStats;
    
    @Schema(description = "新闻发布数")
    private Long totalNewsArticles;
    
    @Schema(description = "新闻按状态分类统计")
    private NewsStatusStatistics newsStatusStats;

    @Schema(description = "全域近视率趋势图表点列表")
    private List<MyopiaRateTrendPoint> myopiaRateTrend;
    
    @Schema(description = "医院机构贡献人次列表（前十）")
    private List<InstitutionContribution> institutionContributions;
    
    /**
     * 用户按身份分类统计
     */
    @Data
    @Schema(description = "用户按身份分类统计")
    public static class UserIdentityStatistics {
        @Schema(description = "家长用户数")
        private Long parentCount;
        
        @Schema(description = "医生用户数")
        private Long doctorCount;
        
        @Schema(description = "管理员用户数")
        private Long adminCount;
        
        @Schema(description = "区域管理员数")
        private Long areaAdminCount;
    }
    
    /**
     * 机构按类型分类统计
     */
    @Data
    @Schema(description = "机构按类型分类统计")
    public static class InstitutionTypeStatistics {
        @Schema(description = "医院数量")
        private Long hospitalCount;
        
        @Schema(description = "学校数量")
        private Long schoolCount;
        
        @Schema(description = "其他机构数量")
        private Long otherCount;
    }
    
    /**
     * 学生按省份分类统计
     */
    @Data
    @Schema(description = "学生按省份分类统计")
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StudentProvinceStatistics {
        @Schema(description = "省份名称")
        private String province;
        
        @Schema(description = "学生数量")
        private Long count;

    }
    
    /**
     * 预约按状态分类统计
     */
    @Data
    @Schema(description = "预约按状态分类统计")
    public static class AppointmentStatusStatistics {
        @Schema(description = "待就诊人数")
        private Long pendingCount;
        
        @Schema(description = "就诊中人数")
        private Long inProgressCount;
        
        @Schema(description = "已就诊人数")
        private Long completedCount;
        
        @Schema(description = "已取消人数")
        private Long cancelledCount;
    }
    
    /**
     * 新闻按状态分类统计
     */
    @Data
    @Schema(description = "新闻按状态分类统计")
    public static class NewsStatusStatistics {
        @Schema(description = "草稿数量")
        private Long draftCount;
        
        @Schema(description = "已发布数量")
        private Long publishedCount;
        
        @Schema(description = "已下架数量")
        private Long offlineCount;
        
        @Schema(description = "总点击量")
        private Long totalViewCount;
    }
    
    /**
     * 近视率趋势图数据点
     */
    @Data
    @Schema(description = "近视率趋势图数据点")
    public static class MyopiaRateTrendPoint {
        @Schema(description = "月份")
        private String date;
        
        @Schema(description = "近视率（百分比）")
        private Double rate;
    }
    
    /**
     * 医院机构贡献人次
     */
    @Data
    @Schema(description = "医院机构贡献人次")
    public static class InstitutionContribution {
        @Schema(description = "医疗机构名称")
        private String institutionName;
        
        @Schema(description = "贡献人次（已结束治疗的预约记录数）")
        private Long contributionCount;
    }
}
