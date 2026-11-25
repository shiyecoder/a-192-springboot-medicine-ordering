package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.MerchantInfo;
import com.medicine.system.mapper.MerchantInfoMapper;
import com.medicine.system.service.MerchantInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商家信息服务实现类
 */
@Service
public class MerchantInfoServiceImpl implements MerchantInfoService {

    @Autowired
    private MerchantInfoMapper merchantInfoMapper;

    /**
     * 根据用户ID查询商家信息
     */
    @Override
    public MerchantInfo findByUserId(Long userId) {
        return merchantInfoMapper.findByUserId(userId);
    }

    /**
     * 分页查询商家列表
     */
    @Override
    public PageResult<MerchantInfo> findList(String companyName, Integer auditStatus, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<MerchantInfo> list = merchantInfoMapper.findList(companyName, auditStatus);
        PageInfo<MerchantInfo> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 保存商家信息：有ID则更新，无ID则新增
     */
    @Override
    public void save(MerchantInfo info) {
        if (info.getId() != null) {
            merchantInfoMapper.update(info);
        } else {
            info.setAuditStatus(0);
            merchantInfoMapper.insert(info);
        }
    }

    /**
     * 审核商家
     */
    @Override
    public void audit(Long id, Integer auditStatus, String auditRemark) {
        merchantInfoMapper.audit(id, auditStatus, auditRemark);
    }
}
