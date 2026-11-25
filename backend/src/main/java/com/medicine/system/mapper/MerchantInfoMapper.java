package com.medicine.system.mapper;

import com.medicine.system.entity.MerchantInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商家信息数据访问接口
 */
@Mapper
public interface MerchantInfoMapper {
    /** 根据用户ID查询商家信息 */
    MerchantInfo findByUserId(@Param("userId") Long userId);
    /** 根据ID查询 */
    MerchantInfo findById(@Param("id") Long id);
    /** 查询商家列表 */
    List<MerchantInfo> findList(@Param("companyName") String companyName, @Param("auditStatus") Integer auditStatus);
    /** 新增商家信息 */
    int insert(MerchantInfo info);
    /** 更新商家信息 */
    int update(MerchantInfo info);
    /** 审核商家 */
    int audit(@Param("id") Long id, @Param("auditStatus") Integer auditStatus, @Param("auditRemark") String auditRemark);
}
