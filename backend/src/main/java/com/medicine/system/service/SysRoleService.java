package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 */
public interface SysRoleService {

    /**
     * 查询所有角色
     * @return 角色列表
     */
    List<SysRole> findAll();

    /**
     * 分页查询角色列表
     * @param roleName 角色名称（模糊查询）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<SysRole> findList(String roleName, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole findById(Long id);

    /**
     * 新增角色
     * @param role 角色信息
     */
    void insert(SysRole role);

    /**
     * 更新角色
     * @param role 角色信息
     */
    void update(SysRole role);

    /**
     * 根据ID删除角色
     * @param id 角色ID
     */
    void deleteById(Long id);

    /**
     * 为角色分配菜单
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 查询角色拥有的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);
}
