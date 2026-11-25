package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.OrderItem;
import com.medicine.system.entity.Orders;
import com.medicine.system.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/order")
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    /**
     * 查询订单列表（分页，根据角色自动过滤）
     */
    @GetMapping("/list")
    public Result<PageResult<Orders>> list(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String roleKey = (String) request.getAttribute("roleKey");

        Long queryUserId = null;
        Long queryMerchantId = null;

        // 根据角色决定查询范围
        if ("consumer".equals(roleKey) || "purchaser".equals(roleKey)) {
            queryUserId = userId;
        } else if ("merchant".equals(roleKey)) {
            queryMerchantId = userId;
        }
        // admin不限制，查询所有

        return Result.success(ordersService.findList(queryUserId, queryMerchantId, status, orderNo, orderType, pageNum, pageSize));
    }

    /**
     * 根据ID查询订单详情（含订单明细）
     */
    @GetMapping("/{id}")
    public Result<Orders> findById(@PathVariable Long id) {
        return Result.success(ordersService.findById(id));
    }

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<?> create(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            String roleKey = (String) request.getAttribute("roleKey");

            // 解析订单信息
            @SuppressWarnings("unchecked")
            Map<String, Object> orderMap = (Map<String, Object>) params.get("order");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> itemsList = (List<Map<String, Object>>) params.get("items");

            Orders order = new Orders();
            order.setUserId(userId);
            if (orderMap.get("merchantId") != null) {
                order.setMerchantId(Long.valueOf(orderMap.get("merchantId").toString()));
            }
            // totalAmount、payAmount、discountAmount 由后端在 createOrder 中根据优惠活动重新计算
            order.setOrderType("purchaser".equals(roleKey) ? 2 : 1);
            if (orderMap.get("addressId") != null) {
                order.setAddressId(Long.valueOf(orderMap.get("addressId").toString()));
            }
            order.setReceiverName(orderMap.get("receiverName") != null ? orderMap.get("receiverName").toString() : null);
            order.setReceiverPhone(orderMap.get("receiverPhone") != null ? orderMap.get("receiverPhone").toString() : null);
            order.setReceiverAddress(orderMap.get("receiverAddress") != null ? orderMap.get("receiverAddress").toString() : null);
            order.setRemark(orderMap.get("remark") != null ? orderMap.get("remark").toString() : null);

            // 解析订单明细
            java.util.ArrayList<OrderItem> items = new java.util.ArrayList<>();
            if (itemsList != null) {
                for (Map<String, Object> itemMap : itemsList) {
                    OrderItem item = new OrderItem();
                    item.setMedicineId(Long.valueOf(itemMap.get("medicineId").toString()));
                    item.setMedicineName(itemMap.get("medicineName") != null ? itemMap.get("medicineName").toString() : null);
                    item.setMedicineImage(itemMap.get("medicineImage") != null ? itemMap.get("medicineImage").toString() : null);
                    item.setPrice(new java.math.BigDecimal(itemMap.get("price").toString()));
                    item.setQuantity(Integer.valueOf(itemMap.get("quantity").toString()));
                    item.setTotalPrice(new java.math.BigDecimal(itemMap.get("totalPrice").toString()));
                    items.add(item);
                }
            }

            ordersService.createOrder(order, items);
            return Result.success();
        } catch (Exception e) {
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 支付订单
     */
    @PutMapping("/pay")
    public Result<?> pay(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String payMethod = params.get("payMethod").toString();
        ordersService.payOrder(id, payMethod);
        return Result.success();
    }

    /**
     * 发货
     */
    @PutMapping("/deliver/{id}")
    public Result<?> deliver(@PathVariable Long id) {
        ordersService.deliverOrder(id);
        return Result.success();
    }

    /**
     * 确认收货
     */
    @PutMapping("/finish/{id}")
    public Result<?> finish(@PathVariable Long id) {
        ordersService.finishOrder(id);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        ordersService.cancelOrder(id);
        return Result.success();
    }

    /**
     * 统计订单总数
     */
    @GetMapping("/countTotal")
    public Result<?> countTotal() {
        return Result.success(ordersService.countTotal());
    }

    /**
     * 按状态统计订单数量
     */
    @GetMapping("/countByStatus")
    public Result<?> countByStatus() {
        return Result.success(ordersService.countByStatus());
    }

    /**
     * 统计月度销售额
     */
    @GetMapping("/monthlySales")
    public Result<?> monthlySales() {
        return Result.success(ordersService.countMonthlySales());
    }

    /**
     * 统计当前商家的月度销售额
     */
    @GetMapping("/merchantMonthlySales")
    public Result<?> merchantMonthlySales(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(ordersService.countMerchantMonthlySales(userId));
    }

    /**
     * 统计总销售额
     */
    @GetMapping("/sumTotal")
    public Result<?> sumTotal() {
        return Result.success(ordersService.sumTotalAmount());
    }

    /**
     * 统计当前商家的总销售额
     */
    @GetMapping("/merchantSumTotal")
    public Result<?> merchantSumTotal(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(ordersService.sumMerchantTotalAmount(userId));
    }
}
