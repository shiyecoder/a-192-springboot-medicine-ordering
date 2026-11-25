package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Consultation;
import com.medicine.system.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用药咨询管理控制器
 */
@RestController
@RequestMapping("/api/consultation")
public class ConsultationController {

    @Autowired
    private ConsultationService consultationService;

    /** 查询咨询列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<Consultation>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String roleKey = (String) request.getAttribute("roleKey");
        if ("admin".equals(roleKey) || "merchant".equals(roleKey)) {
            userId = null;
        }
        return Result.success(consultationService.findList(userId, status, title, pageNum, pageSize));
    }

    /** 根据ID查询咨询详情 */
    @GetMapping("/{id}")
    public Result<Consultation> findById(@PathVariable Long id) {
        return Result.success(consultationService.findById(id));
    }

    /** 提交用药咨询 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Consultation consultation, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        consultation.setUserId(userId);
        consultationService.insert(consultation);
        return Result.success();
    }

    /** 审核咨询 */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        consultationService.audit(id, status);
        return Result.success();
    }

    /** 回复咨询 */
    @PutMapping("/reply")
    public Result<?> reply(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long id = Long.valueOf(params.get("id").toString());
        String replyContent = params.get("replyContent").toString();
        Long replyUserId = (Long) request.getAttribute("userId");
        consultationService.reply(id, replyContent, replyUserId);
        return Result.success();
    }

    /** 删除咨询 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        consultationService.deleteById(id);
        return Result.success();
    }
}
