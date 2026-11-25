package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 仪表盘数据控制器 - 提供各角色首页统计数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private OrdersService ordersService;

    /**
     * 管理员仪表盘数据
     */
    @GetMapping("/admin")
    public Result<Map<String, Object>> admin() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", sysUserService.countTotal());
        data.put("medicineCount", medicineService.countTotal());
        data.put("orderCount", ordersService.countTotal());
        data.put("totalSales", ordersService.sumTotalAmount());
        data.put("orderStatusCount", ordersService.countByStatus());
        data.put("monthlySales", ordersService.countMonthlySales());
        data.put("userRoleCount", sysUserService.countByRole());
        data.put("medicineCategoryCount", medicineService.countByMerchant());
        return Result.success(data);
    }

    /**
     * 商家仪表盘数据
     */
    @GetMapping("/merchant")
    public Result<Map<String, Object>> merchant(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = new HashMap<>();
        data.put("medicineCount", medicineService.countTotal());
        data.put("orderCount", ordersService.countTotal());
        data.put("totalSales", ordersService.sumMerchantTotalAmount(userId));
        data.put("monthlySales", ordersService.countMerchantMonthlySales(userId));
        data.put("orderStatusCount", ordersService.countByStatus());
        data.put("topSales", medicineService.findTopSales(10));
        return Result.success(data);
    }

    /**
     * 采购商仪表盘数据
     */
    @GetMapping("/purchaser")
    public Result<Map<String, Object>> purchaser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = new HashMap<>();
        data.put("orderCount", ordersService.countTotal());
        data.put("totalSpent", ordersService.sumTotalAmount());
        data.put("monthlySales", ordersService.countMonthlySales());
        data.put("orderStatusCount", ordersService.countByStatus());
        return Result.success(data);
    }

    /**
     * 消费者仪表盘数据
     */
    @GetMapping("/consumer")
    public Result<Map<String, Object>> consumer(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = new HashMap<>();
        data.put("orderCount", ordersService.countTotal());
        data.put("orderStatusCount", ordersService.countByStatus());
        data.put("topSales", medicineService.findTopSales(10));
        return Result.success(data);
    }
}
