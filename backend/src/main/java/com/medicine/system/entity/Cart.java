package com.medicine.system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车实体类
 */
@Data
public class Cart {
    /** 购物车ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 药品ID */
    private Long medicineId;
    /** 数量 */
    private Integer quantity;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 药品名称（非数据库字段） */
    private String medicineName;
    /** 药品图片（非数据库字段） */
    private String medicineImage;
    /** 药品价格（非数据库字段） */
    private BigDecimal price;
    /** 批发价（非数据库字段） */
    private BigDecimal wholesalePrice;
    /** 药品库存（非数据库字段） */
    private Integer stock;
    /** 药品单位（非数据库字段） */
    private String unit;
    /** 商家ID（非数据库字段） */
    private Long merchantId;
}
