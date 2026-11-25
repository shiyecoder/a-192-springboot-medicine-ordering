package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Promotion;

import java.util.List;

/**
 * 优惠活动服务接口
 */
public interface PromotionService {

    /**
     * 分页查询活动列表
     * @param title 活动标题（模糊查询）
     * @param status 状态
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Promotion> findList(String title, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询活动
     * @param id 活动ID
     * @return 活动信息
     */
    Promotion findById(Long id);

    /**
     * 新增活动
     * @param promotion 活动信息
     */
    void insert(Promotion promotion);

    /**
     * 更新活动
     * @param promotion 活动信息
     */
    void update(Promotion promotion);

    /**
     * 根据ID删除活动
     * @param id 活动ID
     */
    void deleteById(Long id);

    /**
     * 查询当前有效活动
     * @return 有效活动列表
     */
    List<Promotion> findActive();

    /**
     * 根据药品ID查询当前有效的最优折扣活动
     * @param medicineId 药品ID
     * @return 最优折扣活动
     */
    Promotion findActiveByMedicineId(Long medicineId);

    /**
     * 批量查询多个药品的有效活动
     * @param medicineIds 药品ID列表
     * @return 有效活动列表
     */
    List<Promotion> findActiveByMedicineIds(List<Long> medicineIds);
}
