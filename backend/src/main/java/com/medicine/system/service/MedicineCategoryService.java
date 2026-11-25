package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.MedicineCategory;

import java.util.List;
import java.util.Map;

/**
 * 药品分类服务接口
 */
public interface MedicineCategoryService {

    /**
     * 查询所有分类
     * @return 分类列表
     */
    List<MedicineCategory> findAll();

    /**
     * 分页查询分类列表
     * @param categoryName 分类名称（模糊查询）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<MedicineCategory> findList(String categoryName, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询分类
     * @param id 分类ID
     * @return 分类信息
     */
    MedicineCategory findById(Long id);

    /**
     * 获取分类树形结构
     * @return 分类树形列表
     */
    List<MedicineCategory> findTree();

    /**
     * 新增分类
     * @param category 分类信息
     */
    void insert(MedicineCategory category);

    /**
     * 更新分类
     * @param category 分类信息
     */
    void update(MedicineCategory category);

    /**
     * 根据ID删除分类
     * @param id 分类ID
     */
    void deleteById(Long id);

    /**
     * 统计各分类药品数量
     * @return 统计结果
     */
    List<Map<String, Object>> countMedicineByCategory();
}
