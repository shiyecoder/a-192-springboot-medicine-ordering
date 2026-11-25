package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.StockWarning;

/**
 * 库存预警服务接口
 */
public interface StockWarningService {

    /**
     * 分页查询预警列表
     * @param userId 用户ID
     * @param status 状态
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<StockWarning> findList(Long userId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询预警
     * @param id 预警ID
     * @return 预警信息
     */
    StockWarning findById(Long id);

    /**
     * 新增预警
     * @param warning 预警信息
     */
    void insert(StockWarning warning);

    /**
     * 更新预警
     * @param warning 预警信息
     */
    void update(StockWarning warning);

    /**
     * 根据ID删除预警
     * @param id 预警ID
     */
    void deleteById(Long id);
}
