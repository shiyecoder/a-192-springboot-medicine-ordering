package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Feedback;

/**
 * 售后反馈服务接口
 */
public interface FeedbackService {

    /**
     * 分页查询反馈列表
     * @param userId 用户ID
     * @param status 状态
     * @param type 反馈类型
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Feedback> findList(Long userId, Integer status, Integer type, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询反馈
     * @param id 反馈ID
     * @return 反馈信息
     */
    Feedback findById(Long id);

    /**
     * 新增反馈
     * @param feedback 反馈信息
     */
    void insert(Feedback feedback);

    /**
     * 审核反馈
     * @param id 反馈ID
     * @param status 审核状态（1通过 4驳回）
     */
    void audit(Long id, Integer status);

    /**
     * 回复反馈
     * @param id 反馈ID
     * @param replyContent 回复内容
     * @param status 状态
     */
    void reply(Long id, String replyContent, Integer status);

    /**
     * 根据ID删除反馈
     * @param id 反馈ID
     */
    void deleteById(Long id);
}
