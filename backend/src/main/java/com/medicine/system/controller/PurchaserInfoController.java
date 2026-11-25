package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.PurchaserInfo;
import com.medicine.system.service.PurchaserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 采购商信息管理控制器
 */
@RestController
@RequestMapping("/api/purchaser")
public class PurchaserInfoController {

    @Autowired
    private PurchaserInfoService purchaserInfoService;

    /** 获取当前用户的采购商信息 */
    @GetMapping("/info")
    public Result<PurchaserInfo> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(purchaserInfoService.findByUserId(userId));
    }

    /** 提交采购商入驻申请 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody PurchaserInfo purchaserInfo, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        purchaserInfo.setUserId(userId);
        purchaserInfoService.save(purchaserInfo);
        return Result.success();
    }

    /** 查询采购商列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<PurchaserInfo>> list(
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(purchaserInfoService.findList(companyName, auditStatus, pageNum, pageSize));
    }

    /** 审核采购商 */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer auditStatus = Integer.valueOf(params.get("auditStatus").toString());
        String auditRemark = params.get("auditRemark") != null ? params.get("auditRemark").toString() : null;
        purchaserInfoService.audit(id, auditStatus, auditRemark);
        return Result.success();
    }
}
