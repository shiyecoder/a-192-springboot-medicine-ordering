package com.medicine.system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.medicine.system.common.PageResult;
import com.medicine.system.entity.MedicineCategory;
import com.medicine.system.mapper.MedicineCategoryMapper;
import com.medicine.system.service.MedicineCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 药品分类服务实现类
 */
@Service
public class MedicineCategoryServiceImpl implements MedicineCategoryService {

    @Autowired
    private MedicineCategoryMapper medicineCategoryMapper;

    /**
     * 查询所有分类
     */
    @Override
    public List<MedicineCategory> findAll() {
        return medicineCategoryMapper.findAll();
    }

    /**
     * 分页查询分类列表
     */
    @Override
    public PageResult<MedicineCategory> findList(String categoryName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<MedicineCategory> list = medicineCategoryMapper.findList(categoryName);
        PageInfo<MedicineCategory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询分类
     */
    @Override
    public MedicineCategory findById(Long id) {
        return medicineCategoryMapper.findById(id);
    }

    /**
     * 获取分类树形结构
     */
    @Override
    public List<MedicineCategory> findTree() {
        List<MedicineCategory> all = medicineCategoryMapper.findAll();
        return buildCategoryTree(all);
    }

    /**
     * 新增分类
     */
    @Override
    public void insert(MedicineCategory category) {
        medicineCategoryMapper.insert(category);
    }

    /**
     * 更新分类
     */
    @Override
    public void update(MedicineCategory category) {
        medicineCategoryMapper.update(category);
    }

    /**
     * 根据ID删除分类
     */
    @Override
    public void deleteById(Long id) {
        medicineCategoryMapper.deleteById(id);
    }

    /**
     * 统计各分类药品数量
     */
    @Override
    public List<Map<String, Object>> countMedicineByCategory() {
        return medicineCategoryMapper.countMedicineByCategory();
    }

    /**
     * 构建分类树形结构：将平铺列表转换为父子嵌套的树形结构
     */
    private List<MedicineCategory> buildCategoryTree(List<MedicineCategory> list) {
        List<MedicineCategory> tree = new ArrayList<>();
        for (MedicineCategory category : list) {
            if (category.getParentId() == null || category.getParentId() == 0) {
                category.setChildren(getChildren(category.getId(), list));
                tree.add(category);
            }
        }
        return tree;
    }

    /**
     * 递归获取子分类
     */
    private List<MedicineCategory> getChildren(Long parentId, List<MedicineCategory> list) {
        List<MedicineCategory> children = new ArrayList<>();
        for (MedicineCategory category : list) {
            if (parentId.equals(category.getParentId())) {
                category.setChildren(getChildren(category.getId(), list));
                children.add(category);
            }
        }
        return children;
    }
}
