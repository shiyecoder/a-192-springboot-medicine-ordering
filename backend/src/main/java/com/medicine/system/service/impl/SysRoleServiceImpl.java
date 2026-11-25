package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysRole;
import com.medicine.system.mapper.SysRoleMapper;
import com.medicine.system.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色服务实现类
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 查询所有角色
     */
    @Override
    public List<SysRole> findAll() {
        return sysRoleMapper.findAll();
    }

    /**
     * 分页查询角色列表
     */
    @Override
    public PageResult<SysRole> findList(String roleName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.findList(roleName);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询角色
     */
    @Override
    public SysRole findById(Long id) {
        return sysRoleMapper.findById(id);
    }

    /**
     * 新增角色
     */
    @Override
    public void insert(SysRole role) {
        sysRoleMapper.insert(role);
    }

    /**
     * 更新角色
     */
    @Override
    public void update(SysRole role) {
        sysRoleMapper.update(role);
    }

    /**
     * 根据ID删除角色
     */
    @Override
    public void deleteById(Long id) {
        sysRoleMapper.deleteById(id);
    }

    /**
     * 为角色分配菜单：先删除旧的关联，再插入新的关联
     */
    @Override
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除角色原有的菜单关联
        sysRoleMapper.deleteRoleMenus(roleId);
        // 如果菜单列表不为空，则批量插入新的关联
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMapper.insertRoleMenus(roleId, menuIds);
        }
    }

    /**
     * 查询角色拥有的菜单ID列表
     */
    @Override
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        return sysRoleMapper.findMenuIdsByRoleId(roleId);
    }
}
