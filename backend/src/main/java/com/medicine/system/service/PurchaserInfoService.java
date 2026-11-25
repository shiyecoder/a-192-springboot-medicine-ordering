package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.PurchaserInfo;

/**
 * 采购商信息服务接口
 */
public interface PurchaserInfoService {

    /**
     * 根据用户ID查询采购商信息
     * @param userId 用户ID
     * @return 采购商信息
     */
    PurchaserInfo findByUserId(Long userId);

    /**
     * 分页查询采购商列表
     * @param companyName 公司名称（模糊查询）
     * @param auditStatus 审核状态
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<PurchaserInfo> findList(String companyName, Integer auditStatus, Integer pageNum, Integer pageSize);

    /**
     * 保存采购商信息（新增或更新）
     * @param info 采购商信息
     */
    void save(PurchaserInfo info);

    /**
     * 审核采购商
     * @param id 采购商ID
     * @param auditStatus 审核状态
     * @param auditRemark 审核备注
     */
    void audit(Long id, Integer auditStatus, String auditRemark);
}
