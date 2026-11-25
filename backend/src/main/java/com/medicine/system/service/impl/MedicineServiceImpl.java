package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Medicine;
import com.medicine.system.mapper.MedicineMapper;
import com.medicine.system.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 药品服务实现类
 */
@Service
public class MedicineServiceImpl implements MedicineService {

    @Autowired
    private MedicineMapper medicineMapper;

    /**
     * 分页查询药品列表
     */
    @Override
    public PageResult<Medicine> findList(String medicineName, Long categoryId, Long merchantId, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Medicine> list = medicineMapper.findList(medicineName, categoryId, merchantId, status);
        PageInfo<Medicine> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询药品
     */
    @Override
    public Medicine findById(Long id) {
        return medicineMapper.findById(id);
    }

    /**
     * 新增药品，状态默认为0（待审核）
     */
    @Override
    public void insert(Medicine medicine) {
        medicine.setStatus(0);
        medicine.setSales(0);
        medicineMapper.insert(medicine);
    }

    /**
     * 更新药品信息
     */
    @Override
    public void update(Medicine medicine) {
        medicineMapper.update(medicine);
    }

    /**
     * 根据ID删除药品
     */
    @Override
    public void deleteById(Long id) {
        medicineMapper.deleteById(id);
    }

    /**
     * 审核药品：更新药品状态（1通过/3不通过）
     */
    @Override
    public void audit(Long id, Integer status) {
        Medicine medicine = new Medicine();
        medicine.setId(id);
        medicine.setStatus(status);
        medicineMapper.update(medicine);
    }

    /**
     * 查询已上架药品（前台展示），支持按名称、分类、功效筛选
     */
    @Override
    public PageResult<Medicine> findOnSale(String medicineName, Long categoryId, String efficacy, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Medicine> list = medicineMapper.findOnSale(medicineName, categoryId, efficacy);
        PageInfo<Medicine> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询销量排行
     */
    @Override
    public List<Medicine> findTopSales(int limit) {
        return medicineMapper.findTopSales(limit);
    }

    /**
     * 统计药品总数
     */
    @Override
    public int countTotal() {
        return medicineMapper.countTotal();
    }

    /**
     * 统计各商家药品数量
     */
    @Override
    public List<Map<String, Object>> countByMerchant() {
        return medicineMapper.countByMerchant();
    }
}
