package com.medicine.system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 药品实体类
 */
@Data
public class Medicine {
    /** 药品ID */
    private Long id;
    /** 药品名称 */
    private String medicineName;
    /** 分类ID */
    private Long categoryId;
    /** 商家ID */
    private Long merchantId;
    /** 药品描述 */
    private String description;
    /** 功效 */
    private String efficacy;
    /** 规格 */
    private String specification;
    /** 单位 */
    private String unit;
    /** 零售价 */
    private BigDecimal price;
    /** 批发价 */
    private BigDecimal wholesalePrice;
    /** 库存数量 */
    private Integer stock;
    /** 库存预警阈值 */
    private Integer stockWarning;
    /** 药品图片 */
    private String image;
    /** 生产厂家 */
    private String manufacturer;
    /** 批准文号 */
    private String approvalNumber;
    /** 状态：0待审核 1已上架 2已下架 3审核不通过 */
    private Integer status;
    /** 销量 */
    private Integer sales;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 分类名称（非数据库字段） */
    private String categoryName;
    /** 商家名称（非数据库字段） */
    private String merchantName;
}
