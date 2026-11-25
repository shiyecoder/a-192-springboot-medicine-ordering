package com.medicine.system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单明细实体类
 */
@Data
public class OrderItem {
    /** ID */
    private Long id;
    /** 订单ID */
    private Long orderId;
    /** 药品ID */
    private Long medicineId;
    /** 药品名称 */
    private String medicineName;
    /** 药品图片 */
    private String medicineImage;
    /** 单价 */
    private BigDecimal price;
    /** 数量 */
    private Integer quantity;
    /** 小计 */
    private BigDecimal totalPrice;
    /** 创建时间 */
    private Date createTime;
}
