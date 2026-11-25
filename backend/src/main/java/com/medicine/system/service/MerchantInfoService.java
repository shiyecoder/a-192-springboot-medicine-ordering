package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.MerchantInfo;

/**
 * 商家信息服务接口
 */
public interface MerchantInfoService {

    /**
     * 根据用户ID查询商家信息
     * @param userId 用户ID
     * @return 商家信息
     */
    MerchantInfo findByUserId(Long userId);

    /**
     * 分页查询商家列表
     * @param companyName 公司名称（模糊查询）
     * @param auditStatus 审核状态
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<MerchantInfo> findList(String companyName, Integer auditStatus, Integer pageNum, Integer pageSize);

    /**
     * 保存商家信息（新增或更新）
     * @param info 商家信息
     */
    void save(MerchantInfo info);

    /**
     * 审核商家
     * @param id 商家ID
     * @param auditStatus 审核状态
     * @param auditRemark 审核备注
     */
    void audit(Long id, Integer auditStatus, String auditRemark);
}
