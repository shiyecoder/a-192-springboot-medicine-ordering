package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.MedicineCategory;
import com.medicine.system.service.MedicineCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 药品分类管理控制器
 */
@RestController
@RequestMapping("/api/category")
public class MedicineCategoryController {

    @Autowired
    private MedicineCategoryService medicineCategoryService;

    /** 新增分类 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody MedicineCategory category) {
        medicineCategoryService.insert(category);
        return Result.success();
    }

    /** 更新分类 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody MedicineCategory category) {
        medicineCategoryService.update(category);
        return Result.success();
    }

    /** 删除分类 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        medicineCategoryService.deleteById(id);
        return Result.success();
    }

    /** 查询分类列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<MedicineCategory>> list(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(medicineCategoryService.findList(categoryName, pageNum, pageSize));
    }

    /** 查询所有分类 */
    @GetMapping("/all")
    public Result<List<MedicineCategory>> all() {
        return Result.success(medicineCategoryService.findAll());
    }

    /** 获取分类树形结构 */
    @GetMapping("/tree")
    public Result<List<MedicineCategory>> tree() {
        return Result.success(medicineCategoryService.findTree());
    }

    /** 根据ID查询分类 */
    @GetMapping("/{id}")
    public Result<MedicineCategory> findById(@PathVariable Long id) {
        return Result.success(medicineCategoryService.findById(id));
    }

    /** 统计各分类下的药品数量 */
    @GetMapping("/countMedicine")
    public Result<List<Map<String, Object>>> countMedicine() {
        return Result.success(medicineCategoryService.countMedicineByCategory());
    }
}
