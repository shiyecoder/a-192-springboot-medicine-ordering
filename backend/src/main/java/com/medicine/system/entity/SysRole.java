package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统角色实体类
 */
@Data
public class SysRole {
    /** 角色ID */
    private Long id;
    /** 角色名称 */
    private String roleName;
    /** 角色标识 */
    private String roleKey;
    /** 角色描述 */
    private String description;
    /** 状态：0禁用 1正常 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 角色拥有的菜单ID列表（非数据库字段） */
    private List<Long> menuIds;
}
