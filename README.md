# 基于SpringBoot+Vue的药品订购系统的设计与实现

**项目编号** `A-192`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-192，基于SpringBoot+Vue的药品订购系统的设计与实现」。具体材料以回复为准。

## 项目简介

本系统是一个药品订购平台，涵盖采购商（药店/诊所）、个人消费者、药品商家、平台管理员四个角色。

**技术栈**　后端 SpringBoot + MyBatis + MySQL，前端 Vue3 + Element Plus。

为管理员提供订单、药品、用户、分类、促销、角色等后台管理能力，保证基础数据可维护、业务记录可追溯。

**功能范围覆盖**　处方非处方分类、药品信息与批号、处方上传审核、药师复核、症状品类检索、用药提醒。

#### 适用角色

- **平台管理员(admin)**　系统管理、用户审核、药品审核、运营监管。
- **药品商家(merchant)**　商品管理、库存管理、订单处理、经营分析。
- **采购商(purchaser)**　企业采购、批量订单、库存预警、补货管理。
- **个人消费者(consumer)**　药品购买、订单管理、用药咨询、售后反馈。

#### 核心功能

**公共模块**

登录/注册 - 支持四种角色注册登录，注册时选择角色类型。个人信息管理 - 修改个人信息、修改密码、上传头像（右上角同步显示）。菜单管理 - 基于RBAC的动态菜单（根据角色权限动态获取）。角色管理 - 角色CRUD、为角色分配菜单权限。

**平台管理员模块**

首页仪表盘 - 5-7个统计图表（用户统计、订单统计、销售额趋势、药品分类统计、商家统计、采购商统计、系统访问量）。药品审核 - 审核商家发布的药品信息。分类管理 - 药品分类的增删改查。订单监管 - 查看所有订单，监管交易。内容审核 - 审核评论、广告等内容。菜单管理 - 管理系统菜单（隐藏菜单管理选项本身）。

**药品商家模块**

首页仪表盘 - 销售数据统计图表。商家资质管理 - 商家入驻信息、资质上传与管理。商品管理 - 药品的发布、编辑、上下架、删除。库存管理 - 库存数量管理、库存预警。订单管理 - 处理订单、安排配送、订单状态跟踪。经营数据分析 - 销售分析、库存分析、用户评价分析。

**采购商模块**

企业信息管理 - 企业资质上传与管理。药品采购 - 药品检索、筛选、加入购物车、下单。订单管理 - 订单查询、修改、取消。库存预警 - 设定库存阈值、自动预警、补货建议。价格优惠 - 查看药品价格、优惠活动。

**个人消费者模块**

个人中心 - 个人信息、收货地址管理。药品购买 - 药品检索、选购、按名称/类别/功效搜索。订单管理 - 下单、支付、订单查询。售后反馈 - 退换货、投诉、反馈意见。

- **展示列**　订单编号 / 用户ID / 商家ID / 订单总金额 / 实付金额 / 优惠金额 / 订单状态：0待付款 1已付款 2已发货 3已完成 4已取消 5退货中 6已退货 / 订单类型：1个人订单 2采购订单。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/02.jpg)

[![演示视频 00:15](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/03.jpg)
[![演示视频 00:51](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/04.jpg)

[![演示视频 01:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/05.jpg)
[![演示视频 01:30](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/06.jpg)

[![演示视频 01:48](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/07.jpg)
[![演示视频 02:24](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/08.jpg)

[![系统首页](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/09.jpg)
[![用户管理](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-192/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-192」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
