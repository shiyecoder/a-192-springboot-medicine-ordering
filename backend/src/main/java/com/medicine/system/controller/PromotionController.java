package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Promotion;
import com.medicine.system.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 优惠活动管理控制器
 */
@RestController
@RequestMapping("/api/promotion")
public class PromotionController {

    @Autowired
    private PromotionService promotionService;

    /** 查询活动列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<Promotion>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(promotionService.findList(title, status, pageNum, pageSize));
    }

    /** 根据ID查询活动详情 */
    @GetMapping("/{id}")
    public Result<Promotion> findById(@PathVariable Long id) {
        return Result.success(promotionService.findById(id));
    }

    /** 新增优惠活动 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Promotion promotion) {
        promotionService.insert(promotion);
        return Result.success();
    }

    /** 更新优惠活动 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Promotion promotion) {
        promotionService.update(promotion);
        return Result.success();
    }

    /** 删除优惠活动 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        promotionService.deleteById(id);
        return Result.success();
    }

    /** 查询当前生效的活动列表 */
    @GetMapping("/active")
    public Result<List<Promotion>> active() {
        return Result.success(promotionService.findActive());
    }

    /** 根据药品ID查询当前有效的最优折扣活动 */
    @GetMapping("/activeByMedicine/{medicineId}")
    public Result<Promotion> activeByMedicine(@PathVariable Long medicineId) {
        return Result.success(promotionService.findActiveByMedicineId(medicineId));
    }

    /** 批量查询多个药品的有效活动 */
    @PostMapping("/activeByMedicines")
    public Result<List<Promotion>> activeByMedicines(@RequestBody List<Long> medicineIds) {
        return Result.success(promotionService.findActiveByMedicineIds(medicineIds));
    }
}
