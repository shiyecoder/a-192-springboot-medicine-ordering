package com.medicine.system.mapper;

import com.medicine.system.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色数据访问接口
 */
@Mapper
public interface SysRoleMapper {
    /** 查询所有角色 */
    List<SysRole> findAll();
    /** 根据ID查询角色 */
    SysRole findById(@Param("id") Long id);
    /** 根据角色标识查询 */
    SysRole findByRoleKey(@Param("roleKey") String roleKey);
    /** 查询角色列表（带条件） */
    List<SysRole> findList(@Param("roleName") String roleName);
    /** 新增角色 */
    int insert(SysRole role);
    /** 更新角色 */
    int update(SysRole role);
    /** 删除角色 */
    int deleteById(@Param("id") Long id);
    /** 查询角色拥有的菜单ID */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
    /** 删除角色的所有菜单关联 */
    int deleteRoleMenus(@Param("roleId") Long roleId);
    /** 批量插入角色菜单关联 */
    int insertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
}
