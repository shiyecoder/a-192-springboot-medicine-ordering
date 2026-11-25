package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;

/**
 * 商家信息实体类
 */
@Data
public class MerchantInfo {
    /** ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 企业名称 */
    private String companyName;
    /** 营业执照号 */
    private String licenseNo;
    /** 营业执照图片 */
    private String licenseImage;
    /** 法人代表 */
    private String legalPerson;
    /** 企业地址 */
    private String address;
    /** 联系电话 */
    private String contactPhone;
    /** 审核状态：0待审核 1已通过 2未通过 */
    private Integer auditStatus;
    /** 审核备注 */
    private String auditRemark;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
}
