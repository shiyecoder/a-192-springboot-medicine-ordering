package com.medicine.system.mapper;

import com.medicine.system.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 收货地址数据访问接口
 */
@Mapper
public interface AddressMapper {
    /** 查询用户的所有地址 */
    List<Address> findByUserId(@Param("userId") Long userId);
    /** 根据ID查询 */
    Address findById(@Param("id") Long id);
    /** 新增地址 */
    int insert(Address address);
    /** 更新地址 */
    int update(Address address);
    /** 删除地址 */
    int deleteById(@Param("id") Long id);
    /** 取消用户所有默认地址 */
    int cancelDefault(@Param("userId") Long userId);
}
