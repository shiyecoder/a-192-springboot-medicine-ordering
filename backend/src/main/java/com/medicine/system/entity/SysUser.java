package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;

/**
 * 系统用户实体类
 */
@Data
public class SysUser {
    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 真实姓名 */
    private String realName;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 头像路径 */
    private String avatar;
    /** 角色ID */
    private Long roleId;
    /** 状态：0禁用 1正常 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 角色名称（非数据库字段，用于展示） */
    private String roleName;
    /** 角色标识（非数据库字段） */
    private String roleKey;
}
