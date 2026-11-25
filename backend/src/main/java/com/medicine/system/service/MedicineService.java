package com.medicine.system.service;

import com.medicine.system.common.PageResult;
import com.medicine.system.entity.Medicine;

import java.util.List;
import java.util.Map;

/**
 * 药品服务接口
 */
public interface MedicineService {

    /**
     * 分页查询药品列表
     * @param medicineName 药品名称（模糊查询）
     * @param categoryId 分类ID
     * @param merchantId 商家ID
     * @param status 状态
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Medicine> findList(String medicineName, Long categoryId, Long merchantId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询药品
     * @param id 药品ID
     * @return 药品信息
     */
    Medicine findById(Long id);

    /**
     * 新增药品（状态默认为0-待审核）
     * @param medicine 药品信息
     */
    void insert(Medicine medicine);

    /**
     * 更新药品
     * @param medicine 药品信息
     */
    void update(Medicine medicine);

    /**
     * 根据ID删除药品
     * @param id 药品ID
     */
    void deleteById(Long id);

    /**
     * 审核药品
     * @param id 药品ID
     * @param status 审核状态：1通过 3不通过
     */
    void audit(Long id, Integer status);

    /**
     * 查询已上架药品（前台展示）
     * @param medicineName 药品名称（模糊查询）
     * @param categoryId 分类ID
     * @param efficacy 功效（模糊查询）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Medicine> findOnSale(String medicineName, Long categoryId, String efficacy, Integer pageNum, Integer pageSize);

    /**
     * 查询销量排行
     * @param limit 数量限制
     * @return 药品列表
     */
    List<Medicine> findTopSales(int limit);

    /**
     * 统计药品总数
     * @return 药品总数
     */
    int countTotal();

    /**
     * 统计各商家药品数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByMerchant();
}
