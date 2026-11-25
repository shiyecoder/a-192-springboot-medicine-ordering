package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Feedback;
import com.medicine.system.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 售后反馈管理控制器
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    /** 查询反馈列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<Feedback>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String roleKey = (String) request.getAttribute("roleKey");
        if ("admin".equals(roleKey) || "merchant".equals(roleKey)) {
            userId = null;
        }
        return Result.success(feedbackService.findList(userId, status, type, pageNum, pageSize));
    }

    /** 根据ID查询反馈详情 */
    @GetMapping("/{id}")
    public Result<Feedback> findById(@PathVariable Long id) {
        return Result.success(feedbackService.findById(id));
    }

    /** 提交售后反馈 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Feedback feedback, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        feedback.setUserId(userId);
        feedbackService.insert(feedback);
        return Result.success();
    }

    /** 审核反馈 */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        feedbackService.audit(id, status);
        return Result.success();
    }

    /** 回复反馈 */
    @PutMapping("/reply")
    public Result<?> reply(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String replyContent = params.get("replyContent").toString();
        Integer status = params.get("status") != null ? Integer.valueOf(params.get("status").toString()) : 2;
        feedbackService.reply(id, replyContent, status);
        return Result.success();
    }

    /** 删除反馈 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        feedbackService.deleteById(id);
        return Result.success();
    }
}
