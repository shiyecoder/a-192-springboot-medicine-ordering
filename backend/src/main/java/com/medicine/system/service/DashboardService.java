package com.medicine.system.service;

import java.util.Map;

/**
 * 仪表盘统计服务接口
 */
public interface DashboardService {

    /**
     * 获取管理员仪表盘数据
     * @return 统计数据
     */
    Map<String, Object> getAdminDashboard();

    /**
     * 获取商家仪表盘数据
     * @param merchantId 商家ID
     * @return 统计数据
     */
    Map<String, Object> getMerchantDashboard(Long merchantId);

    /**
     * 获取采购商仪表盘数据
     * @param userId 用户ID
     * @return 统计数据
     */
    Map<String, Object> getPurchaserDashboard(Long userId);

    /**
     * 获取普通消费者仪表盘数据
     * @param userId 用户ID
     * @return 统计数据
     */
    Map<String, Object> getConsumerDashboard(Long userId);
}
