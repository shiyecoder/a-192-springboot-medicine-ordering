package com.medicine.system.mapper;

import com.medicine.system.entity.StockWarning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 库存预警数据访问接口
 */
@Mapper
public interface StockWarningMapper {
    /** 查询预警列表 */
    List<StockWarning> findList(@Param("userId") Long userId, @Param("status") Integer status);
    /** 根据ID查询 */
    StockWarning findById(@Param("id") Long id);
    /** 新增预警 */
    int insert(StockWarning warning);
    /** 更新预警 */
    int update(StockWarning warning);
    /** 删除预警 */
    int deleteById(@Param("id") Long id);
}
