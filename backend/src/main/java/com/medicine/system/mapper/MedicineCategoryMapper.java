package com.medicine.system.mapper;

import com.medicine.system.entity.MedicineCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 药品分类数据访问接口
 */
@Mapper
public interface MedicineCategoryMapper {
    /** 查询所有分类 */
    List<MedicineCategory> findAll();
    /** 根据ID查询分类 */
    MedicineCategory findById(@Param("id") Long id);
    /** 查询分类列表（带条件） */
    List<MedicineCategory> findList(@Param("categoryName") String categoryName);
    /** 新增分类 */
    int insert(MedicineCategory category);
    /** 更新分类 */
    int update(MedicineCategory category);
    /** 删除分类 */
    int deleteById(@Param("id") Long id);
    /** 统计各分类药品数量 */
    List<java.util.Map<String, Object>> countMedicineByCategory();
}
