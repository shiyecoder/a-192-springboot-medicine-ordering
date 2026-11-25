package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;

/**
 * 收货地址实体类
 */
@Data
public class Address {
    /** 地址ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 收货人姓名 */
    private String receiverName;
    /** 收货人电话 */
    private String receiverPhone;
    /** 省 */
    private String province;
    /** 市 */
    private String city;
    /** 区 */
    private String district;
    /** 详细地址 */
    private String detailAddress;
    /** 是否默认：0否 1是 */
    private Integer isDefault;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
}
