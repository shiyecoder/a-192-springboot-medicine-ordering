package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Consultation;
import com.medicine.system.mapper.ConsultationMapper;
import com.medicine.system.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用药咨询服务实现类
 */
@Service
public class ConsultationServiceImpl implements ConsultationService {

    @Autowired
    private ConsultationMapper consultationMapper;

    /**
     * 分页查询咨询列表
     */
    @Override
    public PageResult<Consultation> findList(Long userId, Integer status, String title, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Consultation> list = consultationMapper.findList(userId, status, title);
        PageInfo<Consultation> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询咨询
     */
    @Override
    public Consultation findById(Long id) {
        return consultationMapper.findById(id);
    }

    /**
     * 新增咨询
     */
    @Override
    public void insert(Consultation consultation) {
        consultation.setStatus(0);
        consultationMapper.insert(consultation);
    }

    /**
     * 审核咨询
     */
    @Override
    public void audit(Long id, Integer status) {
        consultationMapper.audit(id, status);
    }

    /**
     * 回复咨询
     */
    @Override
    public void reply(Long id, String replyContent, Long replyUserId) {
        consultationMapper.reply(id, replyContent, replyUserId);
    }

    /**
     * 根据ID删除咨询
     */
    @Override
    public void deleteById(Long id) {
        consultationMapper.deleteById(id);
    }
}
