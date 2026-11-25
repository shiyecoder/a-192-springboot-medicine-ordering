package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.OrderItem;
import com.medicine.system.entity.Orders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单服务接口
 */
public interface OrdersService {

    /**
     * 分页查询订单列表
     * @param userId 用户ID
     * @param merchantId 商家ID
     * @param status 订单状态
     * @param orderNo 订单编号
     * @param orderType 订单类型
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Orders> findList(Long userId, Long merchantId, Integer status, String orderNo, Integer orderType, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询订单（含订单明细）
     * @param id 订单ID
     * @return 订单信息
     */
    Orders findById(Long id);

    /**
     * 创建订单（含订单明细，更新库存和销量）
     * @param order 订单信息
     * @param items 订单明细列表
     */
    void createOrder(Orders order, List<OrderItem> items);

    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 订单状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 支付订单
     * @param id 订单ID
     * @param payMethod 支付方式
     */
    void payOrder(Long id, String payMethod);

    /**
     * 发货
     * @param id 订单ID
     */
    void deliverOrder(Long id);

    /**
     * 完成订单
     * @param id 订单ID
     */
    void finishOrder(Long id);

    /**
     * 取消订单
     * @param id 订单ID
     */
    void cancelOrder(Long id);

    /**
     * 统计订单总数
     * @return 订单总数
     */
    int countTotal();

    /**
     * 统计各状态订单数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByStatus();

    /**
     * 统计月度销售额
     * @return 统计结果
     */
    List<Map<String, Object>> countMonthlySales();

    /**
     * 统计商家月度销售额
     * @param merchantId 商家ID
     * @return 统计结果
     */
    List<Map<String, Object>> countMerchantMonthlySales(Long merchantId);

    /**
     * 统计总销售额
     * @return 总销售额
     */
    Map<String, Object> sumTotalAmount();

    /**
     * 统计商家总销售额
     * @param merchantId 商家ID
     * @return 商家总销售额
     */
    Map<String, Object> sumMerchantTotalAmount(Long merchantId);
}
