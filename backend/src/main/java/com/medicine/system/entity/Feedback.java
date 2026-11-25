package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;

/**
 * 售后反馈实体类
 */
@Data
public class Feedback {
    /** 反馈ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 关联订单ID */
    private Long orderId;
    /** 类型：1退换货 2投诉 3建议 */
    private Integer type;
    /** 反馈标题 */
    private String title;
    /** 反馈内容 */
    private String content;
    /** 反馈图片 */
    private String image;
    /** 回复内容 */
    private String replyContent;
    /** 状态：0待处理 1处理中 2已处理 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
    /** 订单编号（非数据库字段） */
    private String orderNo;
}
