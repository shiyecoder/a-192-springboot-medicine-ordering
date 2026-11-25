package com.medicine.system.service.impl;

import com.medicine.system.entity.Cart;
import com.medicine.system.mapper.CartMapper;
import com.medicine.system.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    /**
     * 查询用户购物车列表
     */
    @Override
    public List<Cart> findByUserId(Long userId) {
        return cartMapper.findByUserId(userId);
    }

    /**
     * 添加药品到购物车：如果该药品已在购物车中，则增加数量；否则新增记录
     */
    @Override
    public void addToCart(Long userId, Long medicineId, Integer quantity) {
        Cart existing = cartMapper.findByUserAndMedicine(userId, medicineId);
        if (existing != null) {
            cartMapper.updateQuantity(existing.getId(), existing.getQuantity() + quantity);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setMedicineId(medicineId);
            cart.setQuantity(quantity);
            cartMapper.insert(cart);
        }
    }

    /**
     * 更新购物车数量
     */
    @Override
    public void updateQuantity(Long id, Integer quantity) {
        cartMapper.updateQuantity(id, quantity);
    }

    /**
     * 根据ID删除购物车记录
     */
    @Override
    public void deleteById(Long id) {
        cartMapper.deleteById(id);
    }

    /**
     * 批量删除购物车记录
     */
    @Override
    public void deleteByIds(List<Long> ids) {
        cartMapper.deleteByIds(ids);
    }

    /**
     * 清空用户购物车
     */
    @Override
    public void clearCart(Long userId) {
        cartMapper.deleteByUserId(userId);
    }
}
