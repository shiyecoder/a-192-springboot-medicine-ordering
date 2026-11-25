package com.medicine.system.mapper;

import com.medicine.system.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 订单数据访问接口
 */
@Mapper
public interface OrdersMapper {
    /** 查询订单列表 */
    List<Orders> findList(@Param("userId") Long userId, @Param("merchantId") Long merchantId,
                          @Param("status") Integer status, @Param("orderNo") String orderNo,
                          @Param("orderType") Integer orderType);
    /** 根据ID查询订单 */
    Orders findById(@Param("id") Long id);
    /** 根据订单号查询 */
    Orders findByOrderNo(@Param("orderNo") String orderNo);
    /** 新增订单 */
    int insert(Orders order);
    /** 更新订单 */
    int update(Orders order);
    /** 更新订单状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    /** 统计订单总数 */
    int countTotal();
    /** 统计各状态订单数量 */
    List<Map<String, Object>> countByStatus();
    /** 统计月度销售额 */
    List<Map<String, Object>> countMonthlySales();
    /** 统计商家月度销售额 */
    List<Map<String, Object>> countMerchantMonthlySales(@Param("merchantId") Long merchantId);
    /** 统计总销售额 */
    Map<String, Object> sumTotalAmount();
    /** 统计商家总销售额 */
    Map<String, Object> sumMerchantTotalAmount(@Param("merchantId") Long merchantId);
}
