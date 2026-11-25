package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Feedback;
import com.medicine.system.mapper.FeedbackMapper;
import com.medicine.system.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 售后反馈服务实现类
 */
@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackMapper feedbackMapper;

    /**
     * 分页查询反馈列表
     */
    @Override
    public PageResult<Feedback> findList(Long userId, Integer status, Integer type, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Feedback> list = feedbackMapper.findList(userId, status, type);
        PageInfo<Feedback> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询反馈
     */
    @Override
    public Feedback findById(Long id) {
        return feedbackMapper.findById(id);
    }

    /**
     * 新增反馈
     */
    @Override
    public void insert(Feedback feedback) {
        feedback.setStatus(0);
        feedbackMapper.insert(feedback);
    }

    /**
     * 审核反馈
     */
    @Override
    public void audit(Long id, Integer status) {
        feedbackMapper.audit(id, status);
    }

    /**
     * 回复反馈
     */
    @Override
    public void reply(Long id, String replyContent, Integer status) {
        feedbackMapper.reply(id, replyContent, status);
    }

    /**
     * 根据ID删除反馈
     */
    @Override
    public void deleteById(Long id) {
        feedbackMapper.deleteById(id);
    }
}
