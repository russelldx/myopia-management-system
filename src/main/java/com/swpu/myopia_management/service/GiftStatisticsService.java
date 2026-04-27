package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.model.vo.GiftVerifyRecordExcelVO;
import com.swpu.myopia_management.model.vo.GiftVerifyRecordVO;
import com.swpu.myopia_management.model.vo.GiftStatisticsVO;
import com.swpu.myopia_management.model.vo.GiftGroupStatisticsVO;
import com.swpu.myopia_management.model.vo.GiftClaimRecordVO;

import java.io.OutputStream;
import java.util.List;

/**
 * 公益礼包统计服务接口
 */
public interface GiftStatisticsService {

    /**
     * 管理员统计今日公益礼包领取和核销情况
     *
     * @param areaCode 区域代码（区域管理员传入，超级管理员传null）
     */
    GiftStatisticsVO getAdminStatisticsToday(String areaCode);

    /**
     * 管理员统计本月公益礼包领取和核销情况
     *
     * @param areaCode 区域代码（区域管理员传入，超级管理员传null）
     */
    GiftStatisticsVO getAdminStatisticsMonthly(String areaCode);

    /**
     * 管理员统计公益礼包领取和核销总量
     *
     * @param areaCode 区域代码（区域管理员传入，超级管理员传null）
     */
    GiftStatisticsVO getAdminStatisticsTotal(String areaCode);

    /**
     * 医院端统计今日核销情况（按分组展示）
     */
    List<GiftGroupStatisticsVO> getDoctorVerifyStatisticsToday();

    /**
     * 医院端统计本月核销情况（按分组展示）
     */
    List<GiftGroupStatisticsVO> getDoctorVerifyStatisticsMonthly();

    /**
     * 医院端统计核销总量（按分组展示）
     */
    List<GiftGroupStatisticsVO> getDoctorVerifyStatisticsTotal();

    /**
     * 管理员分页查询核销记录列表
     *
     * @param areaCode 区域代码（区域管理员传入，超级管理员传null）
     */
    IPage<GiftVerifyRecordVO> getVerifyRecordPage(int pageNum, int pageSize, String groupId, Long giftId, String areaCode);

    /**
     * 管理员分页查询领取记录列表
     *
     * @param areaCode 区域代码（区域管理员传入，超级管理员传null）
     */
    IPage<GiftClaimRecordVO> getClaimRecordPage(int pageNum, int pageSize, String groupId, Long giftId, String areaCode);

    /**
     * 导出管理员核销记录Excel（支持区域过滤）
     *
     * @param groupId  分组ID（可选）
     * @param giftId   礼包ID（可选）
     * @param areaCode 区域代码（区域管理员传入，超级管理员传null）
     * @param outputStream 输出流
     */
    void exportAdminVerifyRecords(String groupId, Long giftId, String areaCode, OutputStream outputStream);
}
