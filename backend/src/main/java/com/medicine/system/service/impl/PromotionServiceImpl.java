package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Promotion;
import com.medicine.system.mapper.PromotionMapper;
import com.medicine.system.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 优惠活动服务实现类
 */
@Service
public class PromotionServiceImpl implements PromotionService {

    @Autowired
    private PromotionMapper promotionMapper;

    /**
     * 分页查询活动列表
     */
    @Override
    public PageResult<Promotion> findList(String title, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Promotion> list = promotionMapper.findList(title, status);
        PageInfo<Promotion> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询活动
     */
    @Override
    public Promotion findById(Long id) {
        return promotionMapper.findById(id);
    }

    /**
     * 新增活动
     */
    @Override
    public void insert(Promotion promotion) {
        promotionMapper.insert(promotion);
    }

    /**
     * 更新活动
     */
    @Override
    public void update(Promotion promotion) {
        promotionMapper.update(promotion);
    }

    /**
     * 根据ID删除活动
     */
    @Override
    public void deleteById(Long id) {
        promotionMapper.deleteById(id);
    }

    /**
     * 查询当前有效活动
     */
    @Override
    public List<Promotion> findActive() {
        return promotionMapper.findActive();
    }

    @Override
    public Promotion findActiveByMedicineId(Long medicineId) {
        return promotionMapper.findActiveByMedicineId(medicineId);
    }

    @Override
    public List<Promotion> findActiveByMedicineIds(List<Long> medicineIds) {
        if (medicineIds == null || medicineIds.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return promotionMapper.findActiveByMedicineIds(medicineIds);
    }
}
