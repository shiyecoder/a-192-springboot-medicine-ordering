package com.medicine.system.service;

import com.medicine.system.entity.Address;

import java.util.List;

/**
 * 收货地址服务接口
 */
public interface AddressService {

    /**
     * 查询用户的所有地址
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> findByUserId(Long userId);

    /**
     * 根据ID查询地址
     * @param id 地址ID
     * @return 地址信息
     */
    Address findById(Long id);

    /**
     * 新增地址（处理默认地址逻辑）
     * @param address 地址信息
     */
    void insert(Address address);

    /**
     * 更新地址（处理默认地址逻辑）
     * @param address 地址信息
     */
    void update(Address address);

    /**
     * 根据ID删除地址
     * @param id 地址ID
     */
    void deleteById(Long id);
}
