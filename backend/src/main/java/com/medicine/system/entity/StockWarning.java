package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;

/**
 * 库存预警实体类
 */
@Data
public class StockWarning {
    /** ID */
    private Long id;
    /** 采购商用户ID */
    private Long userId;
    /** 药品ID */
    private Long medicineId;
    /** 药品名称 */
    private String medicineName;
    /** 当前库存 */
    private Integer currentStock;
    /** 预警阈值 */
    private Integer warningThreshold;
    /** 状态：0预警中 1已补货 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
}
