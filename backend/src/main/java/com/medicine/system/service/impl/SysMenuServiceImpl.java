package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysMenu;
import com.medicine.system.mapper.SysMenuMapper;
import com.medicine.system.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统菜单服务实现类
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有菜单
     */
    @Override
    public List<SysMenu> findAll() {
        return sysMenuMapper.findAll();
    }

    /**
     * 分页查询菜单列表
     */
    @Override
    public PageResult<SysMenu> findList(String menuName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysMenu> list = sysMenuMapper.findList(menuName);
        PageInfo<SysMenu> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询菜单
     */
    @Override
    public SysMenu findById(Long id) {
        return sysMenuMapper.findById(id);
    }

    /**
     * 根据角色ID查询菜单，并构建树形结构
     */
    @Override
    public List<SysMenu> findByRoleId(Long roleId) {
        List<SysMenu> list = sysMenuMapper.findByRoleId(roleId);
        return buildMenuTree(list);
    }

    /**
     * 新增菜单
     */
    @Override
    public void insert(SysMenu menu) {
        sysMenuMapper.insert(menu);
    }

    /**
     * 更新菜单
     */
    @Override
    public void update(SysMenu menu) {
        sysMenuMapper.update(menu);
    }

    /**
     * 根据ID删除菜单
     */
    @Override
    public void deleteById(Long id) {
        sysMenuMapper.deleteById(id);
    }

    /**
     * 构建菜单树形结构：将平铺列表转换为父子嵌套的树形结构
     */
    @Override
    public List<SysMenu> buildMenuTree(List<SysMenu> list) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : list) {
            // parentId为0或null表示顶级菜单
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                menu.setChildren(getChildren(menu.getId(), list));
                tree.add(menu);
            }
        }
        return tree;
    }

    /**
     * 递归获取子菜单
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> list) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : list) {
            if (parentId.equals(menu.getParentId())) {
                menu.setChildren(getChildren(menu.getId(), list));
                children.add(menu);
            }
        }
        return children;
    }
}
