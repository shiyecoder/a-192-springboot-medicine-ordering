package com.medicine.system.mapper;

import com.medicine.system.entity.Promotion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 优惠活动数据访问接口
 */
@Mapper
public interface PromotionMapper {
    /** 查询活动列表 */
    List<Promotion> findList(@Param("title") String title, @Param("status") Integer status);
    /** 根据ID查询 */
    Promotion findById(@Param("id") Long id);
    /** 新增活动 */
    int insert(Promotion promotion);
    /** 更新活动 */
    int update(Promotion promotion);
    /** 删除活动 */
    int deleteById(@Param("id") Long id);
    /** 查询当前有效活动 */
    List<Promotion> findActive();
    /** 根据药品ID查询当前有效的最优折扣活动 */
    Promotion findActiveByMedicineId(@Param("medicineId") Long medicineId);
    /** 批量查询多个药品的有效活动 */
    List<Promotion> findActiveByMedicineIds(@Param("medicineIds") List<Long> medicineIds);
}
