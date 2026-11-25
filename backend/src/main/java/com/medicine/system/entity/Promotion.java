package com.medicine.system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 优惠活动实体类
 */
@Data
public class Promotion {
    /** 活动ID */
    private Long id;
    /** 活动标题 */
    private String title;
    /** 活动描述 */
    private String description;
    /** 折扣率（如 8.0 表示打八折） */
    private BigDecimal discountRate;
    /** 关联药品ID（为空表示全场通用） */
    private Long medicineId;
    /** 开始时间 */
    private Date startTime;
    /** 结束时间 */
    private Date endTime;
    /** 状态：0禁用 1正常 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 药品名称（非数据库字段） */
    private String medicineName;
}
