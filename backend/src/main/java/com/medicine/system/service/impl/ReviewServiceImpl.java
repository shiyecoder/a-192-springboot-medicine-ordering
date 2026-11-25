package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Review;
import com.medicine.system.mapper.ReviewMapper;
import com.medicine.system.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评价服务实现类
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    /**
     * 分页查询评价列表
     */
    @Override
    public PageResult<Review> findList(Long userId, Long medicineId, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Review> list = reviewMapper.findList(userId, medicineId, status);
        PageInfo<Review> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询评价
     */
    @Override
    public Review findById(Long id) {
        return reviewMapper.findById(id);
    }

    /**
     * 新增评价
     */
    @Override
    public void insert(Review review) {
        review.setStatus(0);
        reviewMapper.insert(review);
    }

    /**
     * 审核评价
     */
    @Override
    public void audit(Long id, Integer status) {
        reviewMapper.audit(id, status);
    }

    /**
     * 根据ID删除评价
     */
    @Override
    public void deleteById(Long id) {
        reviewMapper.deleteById(id);
    }
}
