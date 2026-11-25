package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.MerchantInfo;
import com.medicine.system.service.MerchantInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 商家信息管理控制器
 */
@RestController
@RequestMapping("/api/merchant")
public class MerchantInfoController {

    @Autowired
    private MerchantInfoService merchantInfoService;

    /** 获取当前用户的商家信息 */
    @GetMapping("/info")
    public Result<MerchantInfo> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(merchantInfoService.findByUserId(userId));
    }

    /** 提交商家入驻申请 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody MerchantInfo merchantInfo, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        merchantInfo.setUserId(userId);
        merchantInfoService.save(merchantInfo);
        return Result.success();
    }

    /** 查询商家列表（分页） */
    @GetMapping("/list")
    public Result<PageResult<MerchantInfo>> list(
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(merchantInfoService.findList(companyName, auditStatus, pageNum, pageSize));
    }

    /** 审核商家 */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer auditStatus = Integer.valueOf(params.get("auditStatus").toString());
        String auditRemark = params.get("auditRemark") != null ? params.get("auditRemark").toString() : null;
        merchantInfoService.audit(id, auditStatus, auditRemark);
        return Result.success();
    }
}
