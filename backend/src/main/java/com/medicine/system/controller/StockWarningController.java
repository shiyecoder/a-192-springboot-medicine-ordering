package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.StockWarning;
import com.medicine.system.service.StockWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

/**
 * 库存预警管理控制器
 */
@RestController
@RequestMapping("/api/stockWarning")
public class StockWarningController {

    @Autowired
    private StockWarningService stockWarningService;

    /** 查询库存预警列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<StockWarning>> list(
            @RequestParam(required = false) String medicineName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String roleKey = (String) request.getAttribute("roleKey");
        if ("admin".equals(roleKey)) {
            userId = null;
        }
        return Result.success(stockWarningService.findList(userId, status, pageNum, pageSize));
    }

    /** 根据ID查询库存预警详情 */
    @GetMapping("/{id}")
    public Result<StockWarning> findById(@PathVariable Long id) {
        return Result.success(stockWarningService.findById(id));
    }

    /** 新增库存预警 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody StockWarning stockWarning, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        stockWarning.setUserId(userId);
        stockWarningService.insert(stockWarning);
        return Result.success();
    }

    /** 更新库存预警 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody StockWarning stockWarning) {
        stockWarningService.update(stockWarning);
        return Result.success();
    }

    /** 删除库存预警 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        stockWarningService.deleteById(id);
        return Result.success();
    }
}
