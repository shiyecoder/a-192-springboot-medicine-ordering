package com.medicine.system.mapper;

import com.medicine.system.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评价数据访问接口
 */
@Mapper
public interface ReviewMapper {
    /** 查询评价列表 */
    List<Review> findList(@Param("userId") Long userId, @Param("medicineId") Long medicineId, @Param("status") Integer status);
    /** 根据ID查询 */
    Review findById(@Param("id") Long id);
    /** 新增评价 */
    int insert(Review review);
    /** 审核评价 */
    int audit(@Param("id") Long id, @Param("status") Integer status);
    /** 删除评价 */
    int deleteById(@Param("id") Long id);
}
