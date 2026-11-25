package com.medicine.system.mapper;

import com.medicine.system.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜单数据访问接口
 */
@Mapper
public interface SysMenuMapper {
    /** 查询所有菜单 */
    List<SysMenu> findAll();
    /** 根据ID查询菜单 */
    SysMenu findById(@Param("id") Long id);
    /** 根据角色ID查询菜单列表 */
    List<SysMenu> findByRoleId(@Param("roleId") Long roleId);
    /** 新增菜单 */
    int insert(SysMenu menu);
    /** 更新菜单 */
    int update(SysMenu menu);
    /** 删除菜单 */
    int deleteById(@Param("id") Long id);
    /** 查询菜单列表（带条件） */
    List<SysMenu> findList(@Param("menuName") String menuName);
}
