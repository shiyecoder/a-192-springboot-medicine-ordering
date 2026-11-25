package com.medicine.system.mapper;

import com.medicine.system.entity.Medicine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 药品数据访问接口
 */
@Mapper
public interface MedicineMapper {
    /** 查询药品列表（带条件） */
    List<Medicine> findList(@Param("medicineName") String medicineName, @Param("categoryId") Long categoryId,
                            @Param("merchantId") Long merchantId, @Param("status") Integer status);
    /** 根据ID查询药品 */
    Medicine findById(@Param("id") Long id);
    /** 新增药品 */
    int insert(Medicine medicine);
    /** 更新药品 */
    int update(Medicine medicine);
    /** 删除药品 */
    int deleteById(@Param("id") Long id);
    /** 更新库存 */
    int updateStock(@Param("id") Long id, @Param("stock") Integer stock);
    /** 增加销量 */
    int addSales(@Param("id") Long id, @Param("quantity") Integer quantity);
    /** 统计药品总数 */
    int countTotal();
    /** 查询已上架药品（供前台展示） */
    List<Medicine> findOnSale(@Param("medicineName") String medicineName, @Param("categoryId") Long categoryId, @Param("efficacy") String efficacy);
    /** 查询销量TOP10 */
    List<Medicine> findTopSales(@Param("limit") int limit);
    /** 统计各商家药品数量 */
    List<Map<String, Object>> countByMerchant();
}
