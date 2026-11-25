package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Review;

/**
 * 评价服务接口
 */
public interface ReviewService {

    /**
     * 分页查询评价列表
     * @param userId 用户ID
     * @param medicineId 药品ID
     * @param status 状态
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Review> findList(Long userId, Long medicineId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询评价
     * @param id 评价ID
     * @return 评价信息
     */
    Review findById(Long id);

    /**
     * 新增评价
     * @param review 评价信息
     */
    void insert(Review review);

    /**
     * 审核评价
     * @param id 评价ID
     * @param status 审核状态
     */
    void audit(Long id, Integer status);

    /**
     * 根据ID删除评价
     * @param id 评价ID
     */
    void deleteById(Long id);
}
