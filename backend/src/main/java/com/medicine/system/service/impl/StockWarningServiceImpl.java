package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.StockWarning;
import com.medicine.system.mapper.StockWarningMapper;
import com.medicine.system.service.StockWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 库存预警服务实现类
 */
@Service
public class StockWarningServiceImpl implements StockWarningService {

    @Autowired
    private StockWarningMapper stockWarningMapper;

    /**
     * 分页查询预警列表
     */
    @Override
    public PageResult<StockWarning> findList(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockWarning> list = stockWarningMapper.findList(userId, status);
        PageInfo<StockWarning> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询预警
     */
    @Override
    public StockWarning findById(Long id) {
        return stockWarningMapper.findById(id);
    }

    /**
     * 新增预警
     */
    @Override
    public void insert(StockWarning warning) {
        stockWarningMapper.insert(warning);
    }

    /**
     * 更新预警
     */
    @Override
    public void update(StockWarning warning) {
        stockWarningMapper.update(warning);
    }

    /**
     * 根据ID删除预警
     */
    @Override
    public void deleteById(Long id) {
        stockWarningMapper.deleteById(id);
    }
}
