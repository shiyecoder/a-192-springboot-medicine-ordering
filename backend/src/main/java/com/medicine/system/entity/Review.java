package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;

/**
 * 评价实体类
 */
@Data
public class Review {
    /** 评价ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 药品ID */
    private Long medicineId;
    /** 订单ID */
    private Long orderId;
    /** 评分1-5 */
    private Integer rating;
    /** 评价内容 */
    private String content;
    /** 评价图片 */
    private String image;
    /** 状态：0待审核 1已通过 2未通过 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
    /** 药品名称（非数据库字段） */
    private String medicineName;
}
