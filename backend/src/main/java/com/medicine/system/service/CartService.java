package com.medicine.system.service;

import com.medicine.system.entity.Cart;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 查询用户购物车列表
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<Cart> findByUserId(Long userId);

    /**
     * 添加药品到购物车（已存在则增加数量）
     * @param userId 用户ID
     * @param medicineId 药品ID
     * @param quantity 数量
     */
    void addToCart(Long userId, Long medicineId, Integer quantity);

    /**
     * 更新购物车数量
     * @param id 购物车ID
     * @param quantity 数量
     */
    void updateQuantity(Long id, Integer quantity);

    /**
     * 根据ID删除购物车记录
     * @param id 购物车ID
     */
    void deleteById(Long id);

    /**
     * 批量删除购物车记录
     * @param ids 购物车ID列表
     */
    void deleteByIds(List<Long> ids);

    /**
     * 清空用户购物车
     * @param userId 用户ID
     */
    void clearCart(Long userId);
}
