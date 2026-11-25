package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.PurchaserInfo;
import com.medicine.system.mapper.PurchaserInfoMapper;
import com.medicine.system.service.PurchaserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 采购商信息服务实现类
 */
@Service
public class PurchaserInfoServiceImpl implements PurchaserInfoService {

    @Autowired
    private PurchaserInfoMapper purchaserInfoMapper;

    /**
     * 根据用户ID查询采购商信息
     */
    @Override
    public PurchaserInfo findByUserId(Long userId) {
        return purchaserInfoMapper.findByUserId(userId);
    }

    /**
     * 分页查询采购商列表
     */
    @Override
    public PageResult<PurchaserInfo> findList(String companyName, Integer auditStatus, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PurchaserInfo> list = purchaserInfoMapper.findList(companyName, auditStatus);
        PageInfo<PurchaserInfo> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 保存采购商信息：有ID则更新，无ID则新增
     */
    @Override
    public void save(PurchaserInfo info) {
        if (info.getId() != null) {
            purchaserInfoMapper.update(info);
        } else {
            info.setAuditStatus(0);
            purchaserInfoMapper.insert(info);
        }
    }

    /**
     * 审核采购商
     */
    @Override
    public void audit(Long id, Integer auditStatus, String auditRemark) {
        purchaserInfoMapper.audit(id, auditStatus, auditRemark);
    }
}
