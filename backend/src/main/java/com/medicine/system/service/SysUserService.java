package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysUser;

import java.util.List;
import java.util.Map;

/**
 * 系统用户服务接口
 */
public interface SysUserService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户信息（含Token）
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     * @param user 用户信息
     */
    void register(SysUser user);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(Long id);

    /**
     * 分页查询用户列表
     * @param username 用户名（模糊查询）
     * @param roleId 角色ID
     * @param status 状态
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<SysUser> findList(String username, Long roleId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 更新用户信息
     * @param user 用户信息
     */
    void update(SysUser user);

    /**
     * 根据ID删除用户
     * @param id 用户ID
     */
    void deleteById(Long id);

    /**
     * 修改密码
     * @param id 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 更新头像
     * @param id 用户ID
     * @param avatar 头像路径
     */
    void updateAvatar(Long id, String avatar);

    /**
     * 统计各角色用户数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByRole();

    /**
     * 统计用户总数
     * @return 用户总数
     */
    int countTotal();
}
