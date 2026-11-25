-- ============================================
-- 药品订购系统数据库脚本
-- 数据库名：medicine_system
-- ============================================

DROP DATABASE IF EXISTS medicine_system;
CREATE DATABASE medicine_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE medicine_system;

-- ============================================
-- 1. 用户表
-- ============================================
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
  `role_id` BIGINT DEFAULT NULL COMMENT '角色ID',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 角色表
-- ============================================
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_key` VARCHAR(50) NOT NULL COMMENT '角色标识',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================
-- 3. 菜单表
-- ============================================
CREATE TABLE `sys_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
  `path` VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
  `component` VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
  `icon` VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `menu_type` TINYINT DEFAULT 1 COMMENT '菜单类型：1目录 2菜单 3按钮',
  `visible` TINYINT DEFAULT 1 COMMENT '是否可见：0隐藏 1显示',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================
-- 4. 角色菜单关联表
-- ============================================
CREATE TABLE `sys_role_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================
-- 5. 药品分类表
-- ============================================
CREATE TABLE `medicine_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` VARCHAR(100) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品分类表';

-- ============================================
-- 6. 药品表
-- ============================================
CREATE TABLE `medicine` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '药品ID',
  `medicine_name` VARCHAR(200) NOT NULL COMMENT '药品名称',
  `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
  `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID',
  `description` TEXT COMMENT '药品描述',
  `efficacy` VARCHAR(500) DEFAULT NULL COMMENT '功效',
  `specification` VARCHAR(200) DEFAULT NULL COMMENT '规格',
  `unit` VARCHAR(50) DEFAULT NULL COMMENT '单位',
  `price` DECIMAL(10,2) NOT NULL COMMENT '零售价',
  `wholesale_price` DECIMAL(10,2) DEFAULT NULL COMMENT '批发价',
  `stock` INT DEFAULT 0 COMMENT '库存数量',
  `stock_warning` INT DEFAULT 10 COMMENT '库存预警阈值',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '药品图片',
  `manufacturer` VARCHAR(200) DEFAULT NULL COMMENT '生产厂家',
  `approval_number` VARCHAR(100) DEFAULT NULL COMMENT '批准文号',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0待审核 1已上架 2已下架 3审核不通过',
  `sales` INT DEFAULT 0 COMMENT '销量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

-- ============================================
-- 7. 商家信息表
-- ============================================
CREATE TABLE `merchant_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `company_name` VARCHAR(200) NOT NULL COMMENT '企业名称',
  `license_no` VARCHAR(100) DEFAULT NULL COMMENT '营业执照号',
  `license_image` VARCHAR(255) DEFAULT NULL COMMENT '营业执照图片',
  `legal_person` VARCHAR(50) DEFAULT NULL COMMENT '法人代表',
  `address` VARCHAR(500) DEFAULT NULL COMMENT '企业地址',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0待审核 1已通过 2未通过',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家信息表';

-- ============================================
-- 8. 采购商信息表
-- ============================================
CREATE TABLE `purchaser_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `company_name` VARCHAR(200) NOT NULL COMMENT '企业名称',
  `license_no` VARCHAR(100) DEFAULT NULL COMMENT '营业执照号',
  `license_image` VARCHAR(255) DEFAULT NULL COMMENT '营业执照图片',
  `company_type` VARCHAR(50) DEFAULT NULL COMMENT '企业类型（药店/诊所）',
  `legal_person` VARCHAR(50) DEFAULT NULL COMMENT '法人代表',
  `address` VARCHAR(500) DEFAULT NULL COMMENT '企业地址',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0待审核 1已通过 2未通过',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购商信息表';

-- ============================================
-- 9. 收货地址表
-- ============================================
CREATE TABLE `address` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
  `province` VARCHAR(50) DEFAULT NULL COMMENT '省',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区',
  `detail_address` VARCHAR(500) NOT NULL COMMENT '详细地址',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认：0否 1是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ============================================
-- 10. 购物车表
-- ============================================
CREATE TABLE `cart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ============================================
-- 11. 订单表
-- ============================================
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  `pay_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '实付金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `status` TINYINT DEFAULT 0 COMMENT '订单状态：0待付款 1已付款 2已发货 3已完成 4已取消 5退货中 6已退货',
  `order_type` TINYINT DEFAULT 1 COMMENT '订单类型：1个人订单 2采购订单',
  `address_id` BIGINT DEFAULT NULL COMMENT '收货地址ID',
  `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '收货人',
  `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '收货人电话',
  `receiver_address` VARCHAR(500) DEFAULT NULL COMMENT '收货地址',
  `pay_method` VARCHAR(50) DEFAULT NULL COMMENT '支付方式',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `deliver_time` DATETIME DEFAULT NULL COMMENT '发货时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================
-- 12. 订单明细表
-- ============================================
CREATE TABLE `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `medicine_name` VARCHAR(200) DEFAULT NULL COMMENT '药品名称',
  `medicine_image` VARCHAR(255) DEFAULT NULL COMMENT '药品图片',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `quantity` INT NOT NULL COMMENT '数量',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '小计',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ============================================
-- 13. 用药咨询表
-- ============================================
CREATE TABLE `consultation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '咨询ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `title` VARCHAR(200) NOT NULL COMMENT '咨询标题',
  `content` TEXT NOT NULL COMMENT '咨询内容',
  `reply_content` TEXT COMMENT '回复内容',
  `reply_user_id` BIGINT DEFAULT NULL COMMENT '回复人ID',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0待回复 1已回复',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用药咨询表';

-- ============================================
-- 14. 售后反馈表
-- ============================================
CREATE TABLE `feedback` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
  `type` TINYINT DEFAULT 1 COMMENT '类型：1退换货 2投诉 3建议',
  `title` VARCHAR(200) NOT NULL COMMENT '反馈标题',
  `content` TEXT NOT NULL COMMENT '反馈内容',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '反馈图片',
  `reply_content` TEXT COMMENT '回复内容',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0待处理 1处理中 2已处理',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后反馈表';

-- ============================================
-- 15. 库存预警表
-- ============================================
CREATE TABLE `stock_warning` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '采购商用户ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `medicine_name` VARCHAR(200) DEFAULT NULL COMMENT '药品名称',
  `current_stock` INT DEFAULT 0 COMMENT '当前库存',
  `warning_threshold` INT DEFAULT 10 COMMENT '预警阈值',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0预警中 1已补货',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警表';

-- ============================================
-- 16. 优惠活动表
-- ============================================
CREATE TABLE `promotion` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `title` VARCHAR(200) NOT NULL COMMENT '活动标题',
  `description` TEXT COMMENT '活动描述',
  `discount_rate` DECIMAL(3,1) DEFAULT NULL COMMENT '折扣率（如8.0表示打八折）',
  `medicine_id` BIGINT DEFAULT NULL COMMENT '关联药品ID（为空表示全场通用）',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_medicine` (`medicine_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠活动表';

-- ============================================
-- 17. 评价表
-- ============================================
CREATE TABLE `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `order_id` BIGINT DEFAULT NULL COMMENT '订单ID',
  `rating` TINYINT DEFAULT 5 COMMENT '评分1-5',
  `content` TEXT COMMENT '评价内容',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '评价图片',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0待审核 1已通过 2未通过',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_medicine` (`medicine_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ============================================
-- 初始化角色数据
-- ============================================
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `description`, `status`, `create_time`) VALUES
(1, '平台管理员', 'admin', '系统最高权限管理员', 1, '2025-06-15 09:00:00'),
(2, '药品商家', 'merchant', '药品供应商家', 1, '2025-06-15 09:00:00'),
(3, '采购商', 'purchaser', '药店/诊所采购商', 1, '2025-06-15 09:00:00'),
(4, '个人消费者', 'consumer', '个人用户', 1, '2025-06-15 09:00:00');

-- ============================================
-- 初始化菜单数据
-- ============================================
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `sort_order`, `menu_type`, `visible`, `status`, `create_time`) VALUES
-- 管理员菜单
(1, '首页', 0, '/dashboard', 'Dashboard', 'HomeFilled', 1, 2, 1, 1, '2025-06-15 09:00:00'),
(2, '用户管理', 0, '/user', 'UserManage', 'User', 2, 2, 1, 1, '2025-06-15 09:00:00'),
(3, '角色管理', 0, '/role', 'RoleManage', 'UserFilled', 3, 2, 1, 1, '2025-06-15 09:00:00'),
(4, '菜单管理', 0, '/menu', 'MenuManage', 'Menu', 4, 2, 0, 1, '2025-06-15 09:00:00'),
(5, '药品分类', 0, '/category', 'CategoryManage', 'Grid', 5, 2, 1, 1, '2025-06-15 09:00:00'),
(6, '药品审核', 0, '/medicine-audit', 'MedicineAudit', 'Document', 6, 2, 1, 1, '2025-06-15 09:00:00'),
(7, '订单监管', 0, '/order-monitor', 'OrderMonitor', 'List', 7, 2, 1, 1, '2025-06-15 09:00:00'),
(8, '资质审核', 0, '/qualification', 'QualificationAudit', 'Stamp', 8, 2, 1, 1, '2025-06-15 09:00:00'),
(9, '内容审核', 0, '', '', 'ChatDotSquare', 9, 1, 1, 1, '2025-06-15 09:00:00'),
(33, '用药咨询审核', 9, '/audit-consultation', 'AuditConsultation', 'ChatDotRound', 1, 2, 1, 1, '2025-06-15 09:00:00'),
(34, '售后反馈审核', 9, '/audit-feedback', 'AuditFeedback', 'Service', 2, 2, 1, 1, '2025-06-15 09:00:00'),
(10, '优惠活动', 0, '/promotion', 'PromotionManage', 'Present', 10, 2, 1, 1, '2025-06-15 09:00:00'),

-- 商家菜单
(11, '首页', 0, '/dashboard', 'Dashboard', 'HomeFilled', 1, 2, 1, 1, '2025-06-15 09:00:00'),
(12, '商家资质', 0, '/merchant-info', 'MerchantInfo', 'OfficeBuilding', 2, 2, 1, 1, '2025-06-15 09:00:00'),
(13, '商品管理', 0, '/medicine', 'MedicineManage', 'FirstAidKit', 3, 2, 1, 1, '2025-06-15 09:00:00'),
(14, '库存管理', 0, '/stock', 'StockManage', 'Box', 4, 2, 1, 1, '2025-06-15 09:00:00'),
(15, '订单管理', 0, '/order', 'OrderManage', 'Document', 5, 2, 1, 1, '2025-06-15 09:00:00'),
(16, '经营分析', 0, '/analysis', 'DataAnalysis', 'DataAnalysis', 6, 2, 1, 1, '2025-06-15 09:00:00'),
(17, '咨询回复', 0, '/consultation-reply', 'ConsultationReply', 'ChatDotRound', 7, 2, 1, 1, '2025-06-15 09:00:00'),
(32, '售后处理', 0, '/feedback-reply', 'FeedbackReply', 'Service', 8, 2, 1, 1, '2025-06-15 09:00:00'),

-- 采购商菜单
(18, '首页', 0, '/dashboard', 'Dashboard', 'HomeFilled', 1, 2, 1, 1, '2025-06-15 09:00:00'),
(19, '企业资质', 0, '/purchaser-info', 'PurchaserInfo', 'OfficeBuilding', 2, 2, 1, 1, '2025-06-15 09:00:00'),
(20, '药品采购', 0, '/purchase', 'PurchaseMedicine', 'ShoppingCart', 3, 2, 1, 1, '2025-06-15 09:00:00'),
(21, '购物车', 0, '/cart', 'Cart', 'ShoppingCartFull', 4, 2, 1, 1, '2025-06-15 09:00:00'),
(22, '采购订单', 0, '/order', 'OrderManage', 'Document', 5, 2, 1, 1, '2025-06-15 09:00:00'),
(23, '库存预警', 0, '/stock-warning', 'StockWarning', 'Bell', 6, 2, 1, 1, '2025-06-15 09:00:00'),
(24, '价格优惠', 0, '/price-promotion', 'PricePromotion', 'Discount', 7, 2, 1, 1, '2025-06-15 09:00:00'),

-- 消费者菜单
(25, '首页', 0, '/dashboard', 'Dashboard', 'HomeFilled', 1, 2, 1, 1, '2025-06-15 09:00:00'),
(26, '药品购买', 0, '/shop', 'MedicineShop', 'ShoppingBag', 2, 2, 1, 1, '2025-06-15 09:00:00'),
(27, '购物车', 0, '/cart', 'Cart', 'ShoppingCartFull', 3, 2, 1, 1, '2025-06-15 09:00:00'),
(28, '我的订单', 0, '/order', 'OrderManage', 'Document', 4, 2, 1, 1, '2025-06-15 09:00:00'),
(29, '收货地址', 0, '/address', 'AddressManage', 'Location', 5, 2, 1, 1, '2025-06-15 09:00:00'),
(30, '用药咨询', 0, '/consultation', 'Consultation', 'ChatDotRound', 6, 2, 1, 1, '2025-06-15 09:00:00'),
(31, '售后反馈', 0, '/feedback', 'Feedback', 'Service', 7, 2, 1, 1, '2025-06-15 09:00:00');

-- ============================================
-- 初始化角色菜单关联
-- ============================================
-- 管理员拥有菜单 1-10
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,33),(1,34);
-- 商家拥有菜单 11-17,32
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2,11),(2,12),(2,13),(2,14),(2,15),(2,16),(2,17),(2,32);
-- 采购商拥有菜单 18-24
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3,18),(3,19),(3,20),(3,21),(3,22),(3,23),(3,24);
-- 消费者拥有菜单 25-31
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(4,25),(4,26),(4,27),(4,28),(4,29),(4,30),(4,31);

-- ============================================
-- 初始化用户数据（密码均为md5加密的123456）
-- ============================================
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `phone`, `email`, `role_id`, `status`, `create_time`) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@medicine.com', 1, 1, '2025-06-15 09:00:00'),
(2, 'merchant1', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13800000002', 'merchant1@medicine.com', 2, 1, '2025-07-20 14:30:00'),
(3, 'merchant2', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13800000003', 'merchant2@medicine.com', 2, 1, '2025-08-10 10:15:00'),
(4, 'purchaser1', 'e10adc3949ba59abbe56e057f20f883e', '王五', '13800000004', 'purchaser1@medicine.com', 3, 1, '2025-08-25 16:45:00'),
(5, 'purchaser2', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '13800000005', 'purchaser2@medicine.com', 3, 1, '2025-09-05 11:20:00'),
(6, 'consumer1', 'e10adc3949ba59abbe56e057f20f883e', '孙七', '13800000006', 'consumer1@medicine.com', 4, 1, '2025-09-15 08:30:00'),
(7, 'consumer2', 'e10adc3949ba59abbe56e057f20f883e', '周八', '13800000007', 'consumer2@medicine.com', 4, 1, '2025-10-01 13:00:00'),
(8, 'consumer3', 'e10adc3949ba59abbe56e057f20f883e', '吴九', '13800000008', 'consumer3@medicine.com', 4, 1, '2025-10-20 09:45:00'),
(9, 'merchant3', 'e10adc3949ba59abbe56e057f20f883e', '郑十', '13800000009', 'merchant3@medicine.com', 2, 1, '2025-11-05 15:30:00'),
(10, 'purchaser3', 'e10adc3949ba59abbe56e057f20f883e', '钱十一', '13800000010', 'purchaser3@medicine.com', 3, 1, '2025-11-18 10:00:00');

-- ============================================
-- 初始化药品分类数据
-- ============================================
INSERT INTO `medicine_category` (`id`, `category_name`, `parent_id`, `sort_order`, `status`, `create_time`) VALUES
(1, '中成药', 0, 1, 1, '2025-06-20 09:00:00'),
(2, '西药', 0, 2, 1, '2025-06-20 09:00:00'),
(3, '中药饮片', 0, 3, 1, '2025-06-20 09:00:00'),
(4, '保健品', 0, 4, 1, '2025-06-20 09:00:00'),
(5, '医疗器械', 0, 5, 1, '2025-06-20 09:00:00'),
(6, '感冒用药', 2, 1, 1, '2025-06-20 09:00:00'),
(7, '消炎药', 2, 2, 1, '2025-06-20 09:00:00'),
(8, '心脑血管', 2, 3, 1, '2025-06-20 09:00:00'),
(9, '消化系统', 2, 4, 1, '2025-06-20 09:00:00'),
(10, '维生素', 4, 1, 1, '2025-06-20 09:00:00'),
(11, '补益类', 1, 1, 1, '2025-06-20 09:00:00'),
(12, '清热类', 1, 2, 1, '2025-06-20 09:00:00');

-- ============================================
-- 初始化商家信息
-- ============================================
INSERT INTO `merchant_info` (`id`, `user_id`, `company_name`, `license_no`, `legal_person`, `address`, `contact_phone`, `audit_status`, `create_time`) VALUES
(1, 2, '国药集团药品有限公司', 'YY20250001', '张三', '北京市朝阳区建国路88号', '010-88886666', 1, '2025-07-20 14:30:00'),
(2, 3, '华润医药供应链有限公司', 'YY20250002', '李四', '上海市浦东新区陆家嘴路168号', '021-66668888', 1, '2025-08-10 10:15:00'),
(3, 9, '广州白云山医药集团', 'YY20250003', '郑十', '广州市白云区白云大道南1号', '020-36363636', 1, '2025-11-05 15:30:00');

-- ============================================
-- 初始化采购商信息
-- ============================================
INSERT INTO `purchaser_info` (`id`, `user_id`, `company_name`, `license_no`, `company_type`, `legal_person`, `address`, `contact_phone`, `audit_status`, `create_time`) VALUES
(1, 4, '仁爱大药房', 'CG20250001', '药店', '王五', '深圳市南山区科技园路10号', '0755-12345678', 1, '2025-08-25 16:45:00'),
(2, 5, '康健诊所', 'CG20250002', '诊所', '赵六', '杭州市西湖区文三路200号', '0571-87654321', 1, '2025-09-05 11:20:00'),
(3, 10, '百姓药房连锁', 'CG20250003', '药店', '钱十一', '成都市武侯区人民南路四段1号', '028-85858585', 1, '2025-11-18 10:00:00');

-- ============================================
-- 初始化药品数据
-- ============================================
INSERT INTO `medicine` (`id`, `medicine_name`, `category_id`, `merchant_id`, `description`, `efficacy`, `specification`, `unit`, `price`, `wholesale_price`, `stock`, `stock_warning`, `manufacturer`, `approval_number`, `status`, `sales`, `create_time`) VALUES
(1, '板蓝根颗粒', 12, 2, '清热解毒，凉血利咽。用于肺胃热盛所致的咽喉肿痛、口咽干燥。', '清热解毒', '10g*20袋/盒', '盒', 15.80, 10.50, 500, 50, '广州白云山制药', 'Z44021423', 1, 328, '2025-07-25 10:00:00'),
(2, '阿莫西林胶囊', 7, 2, '用于敏感菌所致的各种感染。', '消炎抗菌', '0.25g*24粒/盒', '盒', 12.50, 8.00, 800, 80, '哈药集团', 'H23020932', 1, 562, '2025-07-28 14:30:00'),
(3, '感冒灵颗粒', 6, 3, '解热镇痛。用于感冒引起的头痛、发热、鼻塞、流涕、咽痛。', '解热镇痛', '10g*9袋/盒', '盒', 13.90, 9.20, 600, 60, '华润三九', 'Z44021940', 1, 445, '2025-08-02 09:15:00'),
(4, '六味地黄丸', 11, 2, '滋阴补肾。用于肾阴亏损，头晕耳鸣，腰膝酸软。', '滋阴补肾', '200丸/瓶', '瓶', 25.00, 18.00, 300, 30, '同仁堂', 'Z11020043', 1, 289, '2025-08-15 11:00:00'),
(5, '复方丹参滴丸', 8, 3, '活血化瘀，理气止痛。用于气滞血瘀所致的胸痹。', '活血化瘀', '27mg*180丸/瓶', '瓶', 28.50, 20.00, 400, 40, '天士力', 'Z10950111', 1, 198, '2025-08-20 16:30:00'),
(6, '维生素C片', 10, 2, '用于预防坏血病，也可用于各种急慢性传染疾病及紫癜等的辅助治疗。', '补充维生素C', '0.1g*100片/瓶', '瓶', 8.50, 5.00, 1000, 100, '东北制药', 'H21020557', 1, 876, '2025-09-01 08:45:00'),
(7, '布洛芬缓释胶囊', 6, 3, '用于缓解轻至中度疼痛如头痛、关节痛、偏头痛、牙痛、肌肉痛。', '解热镇痛', '0.3g*20粒/盒', '盒', 16.80, 11.00, 700, 70, '中美史克', 'H20013062', 1, 634, '2025-09-10 13:20:00'),
(8, '健胃消食片', 9, 2, '健胃消食。用于脾胃虚弱，消化不良。', '健胃消食', '0.8g*32片/盒', '盒', 18.00, 12.50, 450, 45, '江中药业', 'Z36021584', 1, 412, '2025-09-18 10:30:00'),
(9, '金银花露', 12, 3, '清热解毒。用于小儿痱毒、暑热口渴。', '清热解毒', '340ml/瓶', '瓶', 9.90, 6.50, 350, 35, '广州王老吉', 'Z44020012', 1, 267, '2025-10-05 15:00:00'),
(10, '钙尔奇D片', 10, 2, '用于妊娠和哺乳期妇女、更年期妇女、老年人等的钙补充剂。', '补钙', '0.6g*60片/瓶', '瓶', 45.00, 32.00, 250, 25, '惠氏制药', 'H10950029', 1, 356, '2025-10-12 09:00:00'),
(11, '连花清瘟胶囊', 12, 3, '清瘟解毒，宣肺泄热。用于流行性感冒属热毒袭肺证。', '清瘟解毒', '0.35g*48粒/盒', '盒', 32.00, 22.00, 550, 55, '以岭药业', 'Z20040063', 1, 723, '2025-10-25 14:15:00'),
(12, '蒙脱石散', 9, 2, '用于成人及儿童急慢性腹泻。', '止泻', '3g*10袋/盒', '盒', 22.50, 15.00, 380, 38, '博福益普生', 'H20000690', 1, 298, '2025-11-02 11:30:00'),
(13, '藿香正气水', 6, 3, '解表化湿，理气和中。用于外感风寒、内伤湿滞。', '解表化湿', '10ml*10支/盒', '盒', 11.00, 7.50, 420, 42, '太极集团', 'Z50020409', 1, 387, '2025-11-15 08:00:00'),
(14, '血压计', 5, 2, '电子血压计，家用臂式全自动智能血压测量仪。', '血压测量', '1台/盒', '台', 189.00, 140.00, 150, 15, '欧姆龙', 'YZB/JPN0458', 1, 145, '2025-11-20 16:00:00'),
(15, '体温计', 5, 3, '电子体温计，腋下测量，快速准确。', '体温测量', '1支/盒', '支', 25.00, 18.00, 200, 20, '鱼跃医疗', 'YZB/SU0892', 1, 234, '2025-12-01 10:00:00');

-- ============================================
-- 初始化收货地址
-- ============================================
INSERT INTO `address` (`id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `is_default`, `create_time`) VALUES
(1, 6, '孙七', '13800000006', '广东省', '深圳市', '南山区', '科技园南路88号创业大厦5楼', 1, '2025-09-15 08:30:00'),
(2, 6, '孙七', '13800000006', '广东省', '深圳市', '福田区', '福华一路1号大中华国际交易广场', 0, '2025-09-20 10:00:00'),
(3, 7, '周八', '13800000007', '浙江省', '杭州市', '西湖区', '文三路269号华星科技大厦', 1, '2025-10-01 13:00:00'),
(4, 8, '吴九', '13800000008', '四川省', '成都市', '高新区', '天府大道北段1700号环球中心', 1, '2025-10-20 09:45:00'),
(5, 4, '王五', '13800000004', '广东省', '深圳市', '南山区', '科技园路10号仁爱大药房', 1, '2025-08-25 16:45:00'),
(6, 5, '赵六', '13800000005', '浙江省', '杭州市', '西湖区', '文三路200号康健诊所', 1, '2025-09-05 11:20:00');

-- ============================================
-- 初始化订单数据
-- ============================================
INSERT INTO `orders` (`id`, `order_no`, `user_id`, `merchant_id`, `total_amount`, `pay_amount`, `status`, `order_type`, `receiver_name`, `receiver_phone`, `receiver_address`, `pay_method`, `pay_time`, `deliver_time`, `finish_time`, `remark`, `create_time`) VALUES
(1, 'ORD202509150001', 6, 2, 28.30, 28.30, 3, 1, '孙七', '13800000006', '广东省深圳市南山区科技园南路88号', '微信支付', '2025-09-15 10:05:00', '2025-09-16 09:00:00', '2025-09-18 14:30:00', NULL, '2025-09-15 10:00:00'),
(2, 'ORD202509200002', 6, 3, 30.70, 30.70, 3, 1, '孙七', '13800000006', '广东省深圳市南山区科技园南路88号', '支付宝', '2025-09-20 15:10:00', '2025-09-21 08:30:00', '2025-09-23 16:00:00', NULL, '2025-09-20 15:00:00'),
(3, 'ORD202510050003', 7, 2, 50.00, 50.00, 3, 1, '周八', '13800000007', '浙江省杭州市西湖区文三路269号', '微信支付', '2025-10-05 11:20:00', '2025-10-06 10:00:00', '2025-10-08 15:00:00', '请尽快发货', '2025-10-05 11:15:00'),
(4, 'ORD202510150004', 8, 3, 32.00, 32.00, 2, 1, '吴九', '13800000008', '四川省成都市高新区天府大道北段1700号', '支付宝', '2025-10-15 09:30:00', '2025-10-16 08:00:00', NULL, NULL, '2025-10-15 09:25:00'),
(5, 'ORD202510250005', 7, 2, 45.00, 45.00, 1, 1, '周八', '13800000007', '浙江省杭州市西湖区文三路269号', '微信支付', '2025-10-25 14:00:00', NULL, NULL, NULL, '2025-10-25 13:55:00'),
(6, 'ORD202511010006', 4, 2, 1580.00, 1580.00, 3, 2, '王五', '13800000004', '广东省深圳市南山区科技园路10号', '银行转账', '2025-11-01 10:15:00', '2025-11-02 09:00:00', '2025-11-04 11:00:00', '批量采购', '2025-11-01 10:00:00'),
(7, 'ORD202511100007', 5, 3, 2250.00, 2250.00, 3, 2, '赵六', '13800000005', '浙江省杭州市西湖区文三路200号', '银行转账', '2025-11-10 11:30:00', '2025-11-11 08:30:00', '2025-11-13 15:00:00', '诊所补货', '2025-11-10 11:20:00'),
(8, 'ORD202511200008', 4, 3, 890.00, 890.00, 2, 2, '王五', '13800000004', '广东省深圳市南山区科技园路10号', '银行转账', '2025-11-20 14:00:00', '2025-11-21 09:00:00', NULL, NULL, '2025-11-20 13:50:00'),
(9, 'ORD202512010009', 6, 2, 189.00, 189.00, 0, 1, '孙七', '13800000006', '广东省深圳市南山区科技园南路88号', NULL, NULL, NULL, NULL, '需要发票', '2025-12-01 16:30:00'),
(10, 'ORD202512050010', 8, 3, 55.80, 55.80, 3, 1, '吴九', '13800000008', '四川省成都市高新区天府大道北段1700号', '微信支付', '2025-12-05 10:10:00', '2025-12-06 08:00:00', '2025-12-08 14:00:00', NULL, '2025-12-05 10:00:00'),
(11, 'ORD202512150011', 7, 2, 22.50, 22.50, 3, 1, '周八', '13800000007', '浙江省杭州市西湖区文三路269号', '支付宝', '2025-12-15 09:20:00', '2025-12-16 08:30:00', '2025-12-18 16:00:00', NULL, '2025-12-15 09:15:00'),
(12, 'ORD202601050012', 10, 2, 3150.00, 3150.00, 3, 2, '钱十一', '13800000010', '四川省成都市武侯区人民南路四段1号', '银行转账', '2026-01-05 10:30:00', '2026-01-06 09:00:00', '2026-01-08 14:00:00', '新年补货', '2026-01-05 10:20:00'),
(13, 'ORD202601200013', 6, 3, 16.80, 16.80, 3, 1, '孙七', '13800000006', '广东省深圳市南山区科技园南路88号', '微信支付', '2026-01-20 15:40:00', '2026-01-21 08:00:00', '2026-01-23 11:00:00', NULL, '2026-01-20 15:35:00'),
(14, 'ORD202602100014', 8, 2, 25.00, 25.00, 1, 1, '吴九', '13800000008', '四川省成都市高新区天府大道北段1700号', '支付宝', '2026-02-10 11:00:00', NULL, NULL, NULL, '2026-02-10 10:55:00'),
(15, 'ORD202603010015', 7, 3, 43.90, 43.90, 0, 1, '周八', '13800000007', '浙江省杭州市西湖区文三路269号', NULL, NULL, NULL, NULL, NULL, '2026-03-01 09:00:00');

-- ============================================
-- 初始化订单明细
-- ============================================
INSERT INTO `order_item` (`order_id`, `medicine_id`, `medicine_name`, `price`, `quantity`, `total_price`, `create_time`) VALUES
(1, 1, '板蓝根颗粒', 15.80, 1, 15.80, '2025-09-15 10:00:00'),
(1, 2, '阿莫西林胶囊', 12.50, 1, 12.50, '2025-09-15 10:00:00'),
(2, 3, '感冒灵颗粒', 13.90, 1, 13.90, '2025-09-20 15:00:00'),
(2, 7, '布洛芬缓释胶囊', 16.80, 1, 16.80, '2025-09-20 15:00:00'),
(3, 4, '六味地黄丸', 25.00, 2, 50.00, '2025-10-05 11:15:00'),
(4, 11, '连花清瘟胶囊', 32.00, 1, 32.00, '2025-10-15 09:25:00'),
(5, 10, '钙尔奇D片', 45.00, 1, 45.00, '2025-10-25 13:55:00'),
(6, 1, '板蓝根颗粒', 10.50, 100, 1050.00, '2025-11-01 10:00:00'),
(6, 6, '维生素C片', 5.00, 50, 250.00, '2025-11-01 10:00:00'),
(6, 8, '健胃消食片', 12.50, 20, 250.00, '2025-11-01 10:00:00'),
(6, 12, '蒙脱石散', 15.00, 2, 30.00, '2025-11-01 10:00:00'),
(7, 3, '感冒灵颗粒', 9.20, 100, 920.00, '2025-11-10 11:20:00'),
(7, 7, '布洛芬缓释胶囊', 11.00, 50, 550.00, '2025-11-10 11:20:00'),
(7, 11, '连花清瘟胶囊', 22.00, 30, 660.00, '2025-11-10 11:20:00'),
(7, 15, '体温计', 18.00, 10, 180.00, '2025-11-10 11:20:00'),
(8, 5, '复方丹参滴丸', 20.00, 30, 600.00, '2025-11-20 13:50:00'),
(8, 9, '金银花露', 6.50, 20, 130.00, '2025-11-20 13:50:00'),
(8, 13, '藿香正气水', 7.50, 20, 150.00, '2025-11-20 13:50:00'),
(9, 14, '血压计', 189.00, 1, 189.00, '2025-12-01 16:30:00'),
(10, 3, '感冒灵颗粒', 13.90, 2, 27.80, '2025-12-05 10:00:00'),
(10, 5, '复方丹参滴丸', 28.00, 1, 28.00, '2025-12-05 10:00:00'),
(11, 12, '蒙脱石散', 22.50, 1, 22.50, '2025-12-15 09:15:00'),
(12, 2, '阿莫西林胶囊', 8.00, 200, 1600.00, '2026-01-05 10:20:00'),
(12, 6, '维生素C片', 5.00, 150, 750.00, '2026-01-05 10:20:00'),
(12, 10, '钙尔奇D片', 32.00, 25, 800.00, '2026-01-05 10:20:00'),
(13, 7, '布洛芬缓释胶囊', 16.80, 1, 16.80, '2026-01-20 15:35:00'),
(14, 4, '六味地黄丸', 25.00, 1, 25.00, '2026-02-10 10:55:00'),
(15, 3, '感冒灵颗粒', 13.90, 2, 27.80, '2026-03-01 09:00:00'),
(15, 7, '布洛芬缓释胶囊', 16.10, 1, 16.10, '2026-03-01 09:00:00');

-- ============================================
-- 初始化用药咨询数据
-- ============================================
INSERT INTO `consultation` (`id`, `user_id`, `title`, `content`, `reply_content`, `reply_user_id`, `status`, `create_time`) VALUES
(1, 6, '感冒药可以和消炎药一起吃吗？', '最近感冒了，想问一下板蓝根颗粒和阿莫西林胶囊可以同时服用吗？', '可以同时服用，板蓝根颗粒属于中成药，阿莫西林属于抗生素，两者不会产生药物相互作用。但建议间隔30分钟服用。', 2, 1, '2025-09-16 10:00:00'),
(2, 7, '六味地黄丸适合什么人群？', '请问六味地黄丸适合年轻人服用吗？有什么注意事项？', '六味地黄丸主要用于肾阴虚证，年轻人如有相关症状可以服用。注意：感冒期间不宜服用，脾胃虚寒者慎用。', 2, 1, '2025-10-08 14:30:00'),
(3, 8, '布洛芬一天最多吃几次？', '牙疼吃了一次布洛芬，想问一下一天最多可以吃几次？', '布洛芬缓释胶囊一般每天2次，每次1粒，间隔12小时。24小时内不超过2粒。如疼痛持续请及时就医。', 3, 1, '2025-10-22 09:15:00'),
(4, 6, '维生素C可以长期服用吗？', '想长期补充维生素C，请问有什么需要注意的？', NULL, NULL, 0, '2025-12-10 16:00:00'),
(5, 7, '复方丹参滴丸的服用方法', '请问复方丹参滴丸是饭前吃还是饭后吃？', NULL, NULL, 0, '2026-01-15 11:30:00');

-- ============================================
-- 初始化售后反馈数据
-- ============================================
INSERT INTO `feedback` (`id`, `user_id`, `order_id`, `type`, `title`, `content`, `reply_content`, `status`, `create_time`) VALUES
(1, 6, 1, 3, '物流速度很快', '药品包装完好，物流速度很快，非常满意！', '感谢您的好评，我们会继续努力！', 2, '2025-09-19 10:00:00'),
(2, 7, 3, 1, '药品包装破损', '收到的六味地黄丸外包装有破损，希望能换一瓶。', '非常抱歉给您带来不便，我们已安排补发，请注意查收。', 2, '2025-10-09 15:30:00'),
(3, 8, 4, 2, '发货太慢', '下单后两天才发货，希望能提高发货速度。', '感谢您的反馈，我们已优化发货流程，后续会尽快处理。', 2, '2025-10-18 11:00:00'),
(4, 6, 9, 1, '想取消订单', '下单后发现买错了，想取消订单退款。', NULL, 0, '2025-12-02 09:00:00'),
(5, 7, NULL, 3, '建议增加药品对比功能', '建议系统增加药品对比功能，方便用户选择合适的药品。', NULL, 1, '2026-02-20 14:00:00');

-- ============================================
-- 初始化库存预警数据
-- ============================================
INSERT INTO `stock_warning` (`id`, `user_id`, `medicine_id`, `medicine_name`, `current_stock`, `warning_threshold`, `status`, `create_time`) VALUES
(1, 4, 1, '板蓝根颗粒', 8, 20, 0, '2025-11-25 09:00:00'),
(2, 4, 3, '感冒灵颗粒', 5, 15, 0, '2025-12-10 10:30:00'),
(3, 5, 7, '布洛芬缓释胶囊', 3, 10, 1, '2025-12-20 14:00:00'),
(4, 5, 11, '连花清瘟胶囊', 6, 20, 0, '2026-01-08 11:00:00'),
(5, 10, 2, '阿莫西林胶囊', 10, 30, 0, '2026-02-15 09:30:00');

-- ============================================
-- 初始化优惠活动数据
-- ============================================
INSERT INTO `promotion` (`id`, `title`, `description`, `discount_rate`, `start_time`, `end_time`, `status`, `create_time`) VALUES
(1, '秋季感冒药促销', '秋季换季，感冒药品全场8折优惠', 0.80, '2025-09-01 00:00:00', '2025-09-30 23:59:59', 1, '2025-08-25 10:00:00'),
(2, '双十一大促', '双十一全场药品满100减20', 0.80, '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, '2025-10-20 09:00:00'),
(3, '年终钜惠', '年终感恩回馈，保健品全场7折', 0.70, '2025-12-20 00:00:00', '2025-12-31 23:59:59', 1, '2025-12-15 10:00:00'),
(4, '春季养生节', '春季养生，中成药及保健品8.5折', 0.85, '2026-03-01 00:00:00', '2026-03-31 23:59:59', 1, '2026-02-25 09:00:00');

-- ============================================
-- 初始化评价数据
-- ============================================
INSERT INTO `review` (`id`, `user_id`, `medicine_id`, `order_id`, `rating`, `content`, `status`, `create_time`) VALUES
(1, 6, 1, 1, 5, '板蓝根颗粒效果很好，感冒好了很多，推荐购买！', 1, '2025-09-19 10:30:00'),
(2, 6, 2, 1, 4, '阿莫西林胶囊消炎效果不错，就是胶囊有点大不太好吞。', 1, '2025-09-19 10:35:00'),
(3, 7, 4, 3, 5, '同仁堂的六味地黄丸品质有保障，一直在吃。', 1, '2025-10-09 11:00:00'),
(4, 6, 3, 2, 4, '感冒灵颗粒味道还行，效果也不错。', 1, '2025-09-24 16:00:00'),
(5, 8, 11, 4, 5, '连花清瘟胶囊家中常备药，效果很好。', 1, '2025-10-20 14:00:00'),
(6, 7, 12, 11, 4, '蒙脱石散止泻效果明显，推荐。', 1, '2025-12-19 10:00:00'),
(7, 8, 3, 10, 5, '感冒灵颗粒一直在用，物美价廉。', 1, '2025-12-09 15:00:00'),
(8, 6, 7, 13, 5, '布洛芬缓释胶囊止痛效果好，见效快。', 1, '2026-01-24 11:00:00');

-- ============================================
-- 优惠活动功能升级：如果在已有数据库上执行，请运行以下迁移SQL
-- ============================================
-- ALTER TABLE `promotion` ADD COLUMN `medicine_id` BIGINT DEFAULT NULL COMMENT '关联药品ID（为空表示全场通用）' AFTER `discount_rate`;
-- ALTER TABLE `promotion` ADD KEY `idx_medicine` (`medicine_id`);
-- ALTER TABLE `promotion` MODIFY COLUMN `discount_rate` DECIMAL(3,1) DEFAULT NULL COMMENT '折扣率（如8.0表示打八折）';
-- ALTER TABLE `orders` ADD COLUMN `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额' AFTER `pay_amount`;

-- ============================================
-- 商家售后处理菜单：如果在已有数据库上执行，请运行以下SQL
-- ============================================
-- INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `sort_order`, `menu_type`, `visible`, `status`, `create_time`) VALUES (32, '售后处理', 0, '/feedback-reply', 'FeedbackReply', 'Service', 8, 2, 1, 1, NOW());
-- INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2, 32);

-- ============================================
-- 内容审核模块升级：如果在已有数据库上执行，请运行以下SQL
-- ============================================
-- UPDATE `sys_menu` SET menu_name='内容审核', parent_id=0, path='', component='', icon='ChatDotSquare', sort_order=9, menu_type=1 WHERE id=9;
-- INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `sort_order`, `menu_type`, `visible`, `status`, `create_time`) VALUES (33, '用药咨询审核', 9, '/audit-consultation', 'AuditConsultation', 'ChatDotRound', 1, 2, 1, 1, NOW());
-- INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `sort_order`, `menu_type`, `visible`, `status`, `create_time`) VALUES (34, '售后反馈审核', 9, '/audit-feedback', 'AuditFeedback', 'Service', 2, 2, 1, 1, NOW());
-- INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1, 33);
-- INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1, 34);
