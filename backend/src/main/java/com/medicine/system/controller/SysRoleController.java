package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysRole;
import com.medicine.system.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /** 新增角色 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysRole role) {
        sysRoleService.insert(role);
        return Result.success();
    }

    /** 更新角色 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        return Result.success();
    }

    /** 删除角色 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysRoleService.deleteById(id);
        return Result.success();
    }

    /** 查询角色列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysRoleService.findList(roleName, pageNum, pageSize));
    }

    /** 查询所有角色 */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        return Result.success(sysRoleService.findAll());
    }

    /** 根据ID查询角色 */
    @GetMapping("/{id}")
    public Result<SysRole> findById(@PathVariable Long id) {
        return Result.success(sysRoleService.findById(id));
    }

    /** 为角色分配菜单 */
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = (List<Long>) params.get("menuIds");
        sysRoleService.assignMenus(roleId, menuIds);
        return Result.success();
    }

    /** 获取角色已分配的菜单ID列表 */
    @GetMapping("/menuIds/{roleId}")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        return Result.success(sysRoleService.findMenuIdsByRoleId(roleId));
    }
}
