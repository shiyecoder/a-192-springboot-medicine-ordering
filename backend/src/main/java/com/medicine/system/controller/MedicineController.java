package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Medicine;
import com.medicine.system.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 药品管理控制器
 */
@RestController
@RequestMapping("/api/medicine")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    /** 新增药品 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Medicine medicine, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        medicine.setMerchantId(userId);
        medicineService.insert(medicine);
        return Result.success();
    }

    /** 更新药品 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Medicine medicine) {
        medicineService.update(medicine);
        return Result.success();
    }

    /** 删除药品 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        medicineService.deleteById(id);
        return Result.success();
    }

    /** 查询药品列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<Medicine>> list(
            @RequestParam(required = false) String medicineName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        String roleKey = (String) request.getAttribute("roleKey");
        Long userId = (Long) request.getAttribute("userId");
        if ("merchant".equals(roleKey)) {
            merchantId = userId;
        }
        return Result.success(medicineService.findList(medicineName, categoryId, merchantId, status, pageNum, pageSize));
    }

    /** 根据ID查询药品 */
    @GetMapping("/{id}")
    public Result<Medicine> findById(@PathVariable Long id) {
        return Result.success(medicineService.findById(id));
    }

    /** 审核药品 */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        medicineService.audit(id, status);
        return Result.success();
    }

    /** 查询已上架药品列表（分页，供前台展示） */
    @GetMapping("/onSale")
    public Result<PageResult<Medicine>> onSale(
            @RequestParam(required = false) String medicineName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String efficacy,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(medicineService.findOnSale(medicineName, categoryId, efficacy, pageNum, pageSize));
    }

    /** 查询销量排行 */
    @GetMapping("/topSales")
    public Result<List<Medicine>> topSales(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(medicineService.findTopSales(limit));
    }

    /** 统计药品总数 */
    @GetMapping("/countTotal")
    public Result<?> countTotal() {
        return Result.success(medicineService.countTotal());
    }

    /** 统计各商家药品数量 */
    @GetMapping("/countByMerchant")
    public Result<?> countByMerchant() {
        return Result.success(medicineService.countByMerchant());
    }
}
