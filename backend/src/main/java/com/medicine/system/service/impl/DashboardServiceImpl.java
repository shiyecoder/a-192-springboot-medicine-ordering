package com.medicine.system.service.impl;

import com.medicine.system.mapper.*;
import com.medicine.system.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 仪表盘统计服务实现类 - 聚合多个Mapper的数据用于仪表盘展示
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private MedicineCategoryMapper medicineCategoryMapper;

    /**
     * 获取管理员仪表盘数据：用户总数、药品总数、订单总数、销售额、
     * 各角色用户统计、各状态订单统计、月度销售额、各分类药品统计、各商家药品统计、销量排行
     */
    @Override
    public Map<String, Object> getAdminDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("userTotal", sysUserMapper.countTotal());
        data.put("medicineTotal", medicineMapper.countTotal());
        data.put("orderTotal", ordersMapper.countTotal());
        data.put("totalAmount", ordersMapper.sumTotalAmount());
        data.put("userByRole", sysUserMapper.countByRole());
        data.put("orderByStatus", ordersMapper.countByStatus());
        data.put("monthlySales", ordersMapper.countMonthlySales());
        data.put("medicineByCategory", medicineCategoryMapper.countMedicineByCategory());
        data.put("medicineByMerchant", medicineMapper.countByMerchant());
        data.put("topSales", medicineMapper.findTopSales(10));
        return data;
    }

    /**
     * 获取商家仪表盘数据：商家药品数、商家订单数、商家销售额、商家月度销售额、销量排行
     */
    @Override
    public Map<String, Object> getMerchantDashboard(Long merchantId) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalAmount", ordersMapper.sumMerchantTotalAmount(merchantId));
        data.put("monthlySales", ordersMapper.countMerchantMonthlySales(merchantId));
        data.put("orderByStatus", ordersMapper.countByStatus());
        data.put("topSales", medicineMapper.findTopSales(10));
        return data;
    }

    /**
     * 获取采购商仪表盘数据：订单统计、月度采购额
     */
    @Override
    public Map<String, Object> getPurchaserDashboard(Long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderByStatus", ordersMapper.countByStatus());
        data.put("monthlySales", ordersMapper.countMonthlySales());
        data.put("topSales", medicineMapper.findTopSales(10));
        return data;
    }

    /**
     * 获取普通消费者仪表盘数据：订单统计、热销药品
     */
    @Override
    public Map<String, Object> getConsumerDashboard(Long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderByStatus", ordersMapper.countByStatus());
        data.put("topSales", medicineMapper.findTopSales(10));
        return data;
    }
}
