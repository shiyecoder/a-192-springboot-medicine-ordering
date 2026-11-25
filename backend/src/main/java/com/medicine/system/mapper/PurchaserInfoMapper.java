package com.medicine.system.mapper;

import com.medicine.system.entity.PurchaserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 采购商信息数据访问接口
 */
@Mapper
public interface PurchaserInfoMapper {
    /** 根据用户ID查询采购商信息 */
    PurchaserInfo findByUserId(@Param("userId") Long userId);
    /** 根据ID查询 */
    PurchaserInfo findById(@Param("id") Long id);
    /** 查询采购商列表 */
    List<PurchaserInfo> findList(@Param("companyName") String companyName, @Param("auditStatus") Integer auditStatus);
    /** 新增采购商信息 */
    int insert(PurchaserInfo info);
    /** 更新采购商信息 */
    int update(PurchaserInfo info);
    /** 审核采购商 */
    int audit(@Param("id") Long id, @Param("auditStatus") Integer auditStatus, @Param("auditRemark") String auditRemark);
}
