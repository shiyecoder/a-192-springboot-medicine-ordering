package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 */
@Data
public class SysMenu {
    /** 菜单ID */
    private Long id;
    /** 菜单名称 */
    private String menuName;
    /** 父菜单ID */
    private Long parentId;
    /** 路由路径 */
    private String path;
    /** 组件路径 */
    private String component;
    /** 菜单图标 */
    private String icon;
    /** 排序 */
    private Integer sortOrder;
    /** 菜单类型：1目录 2菜单 3按钮 */
    private Integer menuType;
    /** 是否可见：0隐藏 1显示 */
    private Integer visible;
    /** 状态：0禁用 1正常 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 子菜单列表（非数据库字段） */
    private List<SysMenu> children;
}
