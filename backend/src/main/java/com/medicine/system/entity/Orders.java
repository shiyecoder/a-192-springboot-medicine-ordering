package com.medicine.system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单实体类
 */
@Data
public class Orders {
    /** 订单ID */
    private Long id;
    /** 订单编号 */
    private String orderNo;
    /** 用户ID */
    private Long userId;
    /** 商家ID */
    private Long merchantId;
    /** 订单总金额 */
    private BigDecimal totalAmount;
    /** 实付金额 */
    private BigDecimal payAmount;
    /** 订单状态：0待付款 1已付款 2已发货 3已完成 4已取消 5退货中 6已退货 */
    private Integer status;
    /** 订单类型：1个人订单 2采购订单 */
    private Integer orderType;
    /** 收货地址ID */
    private Long addressId;
    /** 收货人 */
    private String receiverName;
    /** 收货人电话 */
    private String receiverPhone;
    /** 收货地址 */
    private String receiverAddress;
    /** 支付方式 */
    private String payMethod;
    /** 支付时间 */
    private Date payTime;
    /** 发货时间 */
    private Date deliverTime;
    /** 完成时间 */
    private Date finishTime;
    /** 优惠金额 */
    private BigDecimal discountAmount;
    /** 订单备注 */
    private String remark;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
    /** 商家名称（非数据库字段） */
    private String merchantName;
    /** 订单明细列表（非数据库字段） */
    private List<OrderItem> items;
}
