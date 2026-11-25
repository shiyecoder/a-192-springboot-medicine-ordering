package com.medicine.system.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysUser;
import com.medicine.system.mapper.SysRoleMapper;
import com.medicine.system.mapper.SysUserMapper;
import com.medicine.system.service.SysUserService;
import com.medicine.system.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 系统用户服务实现类
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户登录：验证用户名密码，返回带Token的用户信息
     */
    @Override
    public SysUser login(String username, String password) {
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (!user.getPassword().equals(DigestUtil.md5Hex(password))) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        // 生成JWT Token并设置到password字段返回（前端从此字段获取token）
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRoleKey());
        user.setPassword(token);
        return user;
    }

    /**
     * 用户注册：对密码进行MD5加密后保存
     */
    @Override
    public void register(SysUser user) {
        // 检查用户名是否已存在
        SysUser existing = sysUserMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 密码MD5加密
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        user.setStatus(1);
        sysUserMapper.insert(user);
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    /**
     * 分页查询用户列表
     */
    @Override
    public PageResult<SysUser> findList(String username, Long roleId, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findList(username, roleId, status);
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 更新用户信息
     */
    @Override
    public void update(SysUser user) {
        sysUserMapper.update(user);
    }

    /**
     * 根据ID删除用户
     */
    @Override
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
    }

    /**
     * 修改密码：先验证旧密码，再更新为新密码（MD5加密）
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(DigestUtil.md5Hex(oldPassword))) {
            throw new RuntimeException("旧密码错误");
        }
        sysUserMapper.updatePassword(id, DigestUtil.md5Hex(newPassword));
    }

    /**
     * 更新用户头像路径
     */
    @Override
    public void updateAvatar(Long id, String avatar) {
        sysUserMapper.updateAvatar(id, avatar);
    }

    /**
     * 统计各角色用户数量
     */
    @Override
    public List<Map<String, Object>> countByRole() {
        return sysUserMapper.countByRole();
    }

    /**
     * 统计用户总数
     */
    @Override
    public int countTotal() {
        return sysUserMapper.countTotal();
    }
}
