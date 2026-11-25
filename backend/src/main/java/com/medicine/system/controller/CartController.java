package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.entity.Cart;
import com.medicine.system.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 购物车管理控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /** 获取当前用户的购物车列表 */
    @GetMapping("/list")
    public Result<List<Cart>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(cartService.findByUserId(userId));
    }

    /** 添加商品到购物车 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long medicineId = Long.valueOf(params.get("medicineId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        cartService.addToCart(userId, medicineId, quantity);
        return Result.success();
    }

    /** 更新购物车商品数量 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        cartService.updateQuantity(id, quantity);
        return Result.success();
    }

    /** 删除购物车中的商品 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        cartService.deleteById(id);
        return Result.success();
    }

    /** 批量删除购物车中的商品 */
    @DeleteMapping("/batch")
    public Result<?> batchDelete(@RequestBody List<Long> ids) {
        cartService.deleteByIds(ids);
        return Result.success();
    }

    /** 清空当前用户的购物车 */
    @DeleteMapping("/clear")
    public Result<?> clear(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.clearCart(userId);
        return Result.success();
    }
}
