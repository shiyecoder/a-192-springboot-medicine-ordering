package com.medicine.system.mapper;

import com.medicine.system.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 订单明细数据访问接口
 */
@Mapper
public interface OrderItemMapper {
    /** 根据订单ID查询明细 */
    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);
    /** 批量插入订单明细 */
    int batchInsert(@Param("items") List<OrderItem> items);
    /** 根据订单ID删除明细 */
    int deleteByOrderId(@Param("orderId") Long orderId);
}
