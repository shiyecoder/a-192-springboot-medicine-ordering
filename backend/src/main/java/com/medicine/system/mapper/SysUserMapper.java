package com.medicine.system.mapper;

import com.medicine.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 用户数据访问接口
 */
@Mapper
public interface SysUserMapper {
    /** 根据用户名查询用户 */
    SysUser findByUsername(@Param("username") String username);
    /** 根据ID查询用户 */
    SysUser findById(@Param("id") Long id);
    /** 查询用户列表（带条件） */
    List<SysUser> findList(@Param("username") String username, @Param("roleId") Long roleId, @Param("status") Integer status);
    /** 新增用户 */
    int insert(SysUser user);
    /** 更新用户 */
    int update(SysUser user);
    /** 删除用户 */
    int deleteById(@Param("id") Long id);
    /** 修改密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    /** 更新头像 */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
    /** 统计各角色用户数量 */
    List<Map<String, Object>> countByRole();
    /** 统计用户总数 */
    int countTotal();
}
