package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.entity.Address;
import com.medicine.system.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 收货地址管理控制器
 */
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /** 获取当前用户的收货地址列表 */
    @GetMapping("/list")
    public Result<List<Address>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(addressService.findByUserId(userId));
    }

    /** 新增收货地址 */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Address address, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        address.setUserId(userId);
        addressService.insert(address);
        return Result.success();
    }

    /** 更新收货地址 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Address address) {
        addressService.update(address);
        return Result.success();
    }

    /** 删除收货地址 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        addressService.deleteById(id);
        return Result.success();
    }
}
