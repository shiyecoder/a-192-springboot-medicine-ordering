package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.SysMenu;
import com.medicine.system.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /** 新增菜单 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysMenu menu) {
        sysMenuService.insert(menu);
        return Result.success();
    }

    /** 更新菜单 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        return Result.success();
    }

    /** 删除菜单 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysMenuService.deleteById(id);
        return Result.success();
    }

    /** 查询菜单列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<SysMenu>> list(
            @RequestParam(required = false) String menuName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysMenuService.findList(menuName, pageNum, pageSize));
    }

    /** 查询所有菜单 */
    @GetMapping("/all")
    public Result<List<SysMenu>> all() {
        return Result.success(sysMenuService.findAll());
    }

    /** 根据ID查询菜单 */
    @GetMapping("/{id}")
    public Result<SysMenu> findById(@PathVariable Long id) {
        return Result.success(sysMenuService.findById(id));
    }

    /** 根据角色ID获取菜单树 */
    @GetMapping("/tree/{roleId}")
    public Result<List<SysMenu>> getMenuTree(@PathVariable Long roleId) {
        return Result.success(sysMenuService.findByRoleId(roleId));
    }
}
