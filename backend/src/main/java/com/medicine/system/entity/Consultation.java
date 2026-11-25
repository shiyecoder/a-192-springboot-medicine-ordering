package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用药咨询实体类
 */
@Data
public class Consultation {
    /** 咨询ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 咨询标题 */
    private String title;
    /** 咨询内容 */
    private String content;
    /** 回复内容 */
    private String replyContent;
    /** 回复人ID */
    private Long replyUserId;
    /** 状态：0待回复 1已回复 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
    /** 回复人名称（非数据库字段） */
    private String replyUsername;
}
