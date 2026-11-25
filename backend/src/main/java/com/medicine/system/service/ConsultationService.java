package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Consultation;

/**
 * 用药咨询服务接口
 */
public interface ConsultationService {

    /**
     * 分页查询咨询列表
     * @param userId 用户ID
     * @param status 状态
     * @param title 标题（模糊查询）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Consultation> findList(Long userId, Integer status, String title, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询咨询
     * @param id 咨询ID
     * @return 咨询信息
     */
    Consultation findById(Long id);

    /**
     * 新增咨询
     * @param consultation 咨询信息
     */
    void insert(Consultation consultation);

    /**
     * 审核咨询
     * @param id 咨询ID
     * @param status 审核状态（1通过 3驳回）
     */
    void audit(Long id, Integer status);

    /**
     * 回复咨询
     * @param id 咨询ID
     * @param replyContent 回复内容
     * @param replyUserId 回复用户ID
     */
    void reply(Long id, String replyContent, Long replyUserId);

    /**
     * 根据ID删除咨询
     * @param id 咨询ID
     */
    void deleteById(Long id);
}
