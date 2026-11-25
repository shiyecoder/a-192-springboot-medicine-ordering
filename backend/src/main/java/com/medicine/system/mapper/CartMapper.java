package com.medicine.system.mapper;

import com.medicine.system.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 购物车数据访问接口
 */
@Mapper
public interface CartMapper {
    /** 查询用户购物车列表 */
    List<Cart> findByUserId(@Param("userId") Long userId);
    /** 根据ID查询 */
    Cart findById(@Param("id") Long id);
    /** 查询用户某药品的购物车记录 */
    Cart findByUserAndMedicine(@Param("userId") Long userId, @Param("medicineId") Long medicineId);
    /** 新增购物车 */
    int insert(Cart cart);
    /** 更新数量 */
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);
    /** 删除购物车 */
    int deleteById(@Param("id") Long id);
    /** 清空用户购物车 */
    int deleteByUserId(@Param("userId") Long userId);
    /** 批量删除 */
    int deleteByIds(@Param("ids") List<Long> ids);
}
