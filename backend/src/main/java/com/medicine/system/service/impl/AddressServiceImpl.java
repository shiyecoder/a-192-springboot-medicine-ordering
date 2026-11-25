package com.medicine.system.service.impl;

import com.medicine.system.entity.Address;
import com.medicine.system.mapper.AddressMapper;
import com.medicine.system.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 收货地址服务实现类
 */
@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 查询用户的所有地址
     */
    @Override
    public List<Address> findByUserId(Long userId) {
        return addressMapper.findByUserId(userId);
    }

    /**
     * 根据ID查询地址
     */
    @Override
    public Address findById(Long id) {
        return addressMapper.findById(id);
    }

    /**
     * 新增地址：如果设为默认地址，先取消该用户其他默认地址
     */
    @Override
    public void insert(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.cancelDefault(address.getUserId());
        }
        addressMapper.insert(address);
    }

    /**
     * 更新地址：如果设为默认地址，先取消该用户其他默认地址
     */
    @Override
    public void update(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.cancelDefault(address.getUserId());
        }
        addressMapper.update(address);
    }

    /**
     * 根据ID删除地址
     */
    @Override
    public void deleteById(Long id) {
        addressMapper.deleteById(id);
    }
}
