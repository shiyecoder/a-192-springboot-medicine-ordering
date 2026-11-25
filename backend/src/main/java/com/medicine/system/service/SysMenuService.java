package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 */
public interface SysMenuService {

    /**
     * 查询所有菜单
     * @return 菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 分页查询菜单列表
     * @param menuName 菜单名称（模糊查询）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<SysMenu> findList(String menuName, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    SysMenu findById(Long id);

    /**
     * 根据角色ID查询菜单（树形结构）
     * @param roleId 角色ID
     * @return 菜单树形列表
     */
    List<SysMenu> findByRoleId(Long roleId);

    /**
     * 新增菜单
     * @param menu 菜单信息
     */
    void insert(SysMenu menu);

    /**
     * 更新菜单
     * @param menu 菜单信息
     */
    void update(SysMenu menu);

    /**
     * 根据ID删除菜单
     * @param id 菜单ID
     */
    void deleteById(Long id);

    /**
     * 构建菜单树形结构
     * @param list 菜单平铺列表
     * @return 菜单树形列表
     */
    List<SysMenu> buildMenuTree(List<SysMenu> list);
}
