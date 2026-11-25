package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.OrderItem;
import com.medicine.system.entity.Orders;
import com.medicine.system.entity.Promotion;
import com.medicine.system.mapper.MedicineMapper;
import com.medicine.system.mapper.OrderItemMapper;
import com.medicine.system.mapper.OrdersMapper;
import com.medicine.system.mapper.PromotionMapper;
import com.medicine.system.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 */
@Service
public class OrdersServiceImpl implements OrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private PromotionMapper promotionMapper;

    /**
     * 分页查询订单列表
     */
    @Override
    public PageResult<Orders> findList(Long userId, Long merchantId, Integer status, String orderNo, Integer orderType, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.findList(userId, merchantId, status, orderNo, orderType);
        PageInfo<Orders> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询订单，同时查询订单明细
     */
    @Override
    public Orders findById(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order != null) {
            List<OrderItem> items = orderItemMapper.findByOrderId(id);
            order.setItems(items);
        }
        return order;
    }

    /**
     * 创建订单：生成订单号，查询优惠活动计算折扣，保存订单和明细，扣减库存并增加销量
     */
    @Override
    @Transactional
    public void createOrder(Orders order, List<OrderItem> items) {
        String orderNo = generateOrderNo();
        order.setOrderNo(orderNo);
        order.setStatus(0);

        // 查询所有订单项药品的有效优惠活动，计算折扣
        List<Long> medicineIds = items.stream().map(OrderItem::getMedicineId).collect(Collectors.toList());
        List<Promotion> activePromotions = promotionMapper.findActiveByMedicineIds(medicineIds);

        // 为每个药品找到最优折扣（折扣率最小 = 折扣力度最大），优先匹配指定药品的活动
        Map<Long, Promotion> bestPromotionMap = new HashMap<>();
        Promotion globalPromotion = null;
        for (Promotion p : activePromotions) {
            if (p.getMedicineId() == null) {
                if (globalPromotion == null || p.getDiscountRate().compareTo(globalPromotion.getDiscountRate()) < 0) {
                    globalPromotion = p;
                }
            } else {
                Promotion existing = bestPromotionMap.get(p.getMedicineId());
                if (existing == null || p.getDiscountRate().compareTo(existing.getDiscountRate()) < 0) {
                    bestPromotionMap.put(p.getMedicineId(), p);
                }
            }
        }

        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItem item : items) {
            BigDecimal itemTotal = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            item.setTotalPrice(itemTotal);
            totalAmount = totalAmount.add(itemTotal);

            // 找到该药品的最优折扣
            Promotion bestPromo = bestPromotionMap.get(item.getMedicineId());
            if (bestPromo == null) {
                bestPromo = globalPromotion;
            } else if (globalPromotion != null && globalPromotion.getDiscountRate().compareTo(bestPromo.getDiscountRate()) < 0) {
                bestPromo = globalPromotion;
            }

            if (bestPromo != null) {
                // discountRate 如 8.0 表示打八折，实际折扣比例 = discountRate / 10
                BigDecimal rate = bestPromo.getDiscountRate().divide(new BigDecimal("10"), 2, RoundingMode.HALF_UP);
                BigDecimal discountedPrice = itemTotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);
                BigDecimal itemDiscount = itemTotal.subtract(discountedPrice);
                totalDiscount = totalDiscount.add(itemDiscount);
            }
        }

        order.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        order.setDiscountAmount(totalDiscount.setScale(2, RoundingMode.HALF_UP));
        order.setPayAmount(totalAmount.subtract(totalDiscount).setScale(2, RoundingMode.HALF_UP));

        ordersMapper.insert(order);

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
        }
        orderItemMapper.batchInsert(items);

        for (OrderItem item : items) {
            medicineMapper.addSales(item.getMedicineId(), item.getQuantity());
        }
    }

    /**
     * 更新订单状态
     */
    @Override
    public void updateStatus(Long id, Integer status) {
        ordersMapper.updateStatus(id, status);
    }

    /**
     * 支付订单：更新状态为已付款，记录支付方式和支付时间
     */
    @Override
    public void payOrder(Long id, String payMethod) {
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(1);
        order.setPayMethod(payMethod);
        order.setPayTime(new Date());
        ordersMapper.update(order);
    }

    /**
     * 发货：更新状态为已发货，记录发货时间
     */
    @Override
    public void deliverOrder(Long id) {
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(2);
        order.setDeliverTime(new Date());
        ordersMapper.update(order);
    }

    /**
     * 完成订单：更新状态为已完成，记录完成时间
     */
    @Override
    public void finishOrder(Long id) {
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(3);
        order.setFinishTime(new Date());
        ordersMapper.update(order);
    }

    /**
     * 取消订单：更新状态为已取消，恢复库存和销量
     */
    @Override
    @Transactional
    public void cancelOrder(Long id) {
        Orders existingOrder = ordersMapper.findById(id);
        if (existingOrder == null) {
            throw new RuntimeException("订单不存在");
        }
        ordersMapper.updateStatus(id, 4);

        // 恢复库存并减少销量（传负数量来反向操作）
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        for (OrderItem item : items) {
            medicineMapper.addSales(item.getMedicineId(), -item.getQuantity());
        }
    }

    /**
     * 统计订单总数
     */
    @Override
    public int countTotal() {
        return ordersMapper.countTotal();
    }

    /**
     * 统计各状态订单数量
     */
    @Override
    public List<Map<String, Object>> countByStatus() {
        return ordersMapper.countByStatus();
    }

    /**
     * 统计月度销售额
     */
    @Override
    public List<Map<String, Object>> countMonthlySales() {
        return ordersMapper.countMonthlySales();
    }

    /**
     * 统计商家月度销售额
     */
    @Override
    public List<Map<String, Object>> countMerchantMonthlySales(Long merchantId) {
        return ordersMapper.countMerchantMonthlySales(merchantId);
    }

    /**
     * 统计总销售额
     */
    @Override
    public Map<String, Object> sumTotalAmount() {
        return ordersMapper.sumTotalAmount();
    }

    /**
     * 统计商家总销售额
     */
    @Override
    public Map<String, Object> sumMerchantTotalAmount(Long merchantId) {
        return ordersMapper.sumMerchantTotalAmount(merchantId);
    }

    /**
     * 生成订单号：ORD + yyyyMMddHHmmss + 4位随机数
     */
    private String generateOrderNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String dateStr = sdf.format(new Date());
        int random = new Random().nextInt(9000) + 1000;
        return "ORD" + dateStr + random;
    }
}
