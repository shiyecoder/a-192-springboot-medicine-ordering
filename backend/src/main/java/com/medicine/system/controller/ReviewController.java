package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Review;
import com.medicine.system.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 评价管理控制器
 */
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /** 查询评价列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<Review>> list(
            @RequestParam(required = false) Long medicineId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(reviewService.findList(null, medicineId, status, pageNum, pageSize));
    }

    /** 根据ID查询评价详情 */
    @GetMapping("/{id}")
    public Result<Review> findById(@PathVariable Long id) {
        return Result.success(reviewService.findById(id));
    }

    /** 提交评价 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Review review, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        review.setUserId(userId);
        reviewService.insert(review);
        return Result.success();
    }

    /** 审核评价 */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        reviewService.audit(id, status);
        return Result.success();
    }

    /** 删除评价 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        reviewService.deleteById(id);
        return Result.success();
    }
}
