package com.medicine.system.mapper;

import com.medicine.system.entity.Consultation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用药咨询数据访问接口
 */
@Mapper
public interface ConsultationMapper {
    /** 查询咨询列表 */
    List<Consultation> findList(@Param("userId") Long userId, @Param("status") Integer status, @Param("title") String title);
    /** 根据ID查询 */
    Consultation findById(@Param("id") Long id);
    /** 新增咨询 */
    int insert(Consultation consultation);
    /** 审核咨询 */
    int audit(@Param("id") Long id, @Param("status") Integer status);
    /** 回复咨询 */
    int reply(@Param("id") Long id, @Param("replyContent") String replyContent, @Param("replyUserId") Long replyUserId);
    /** 删除咨询 */
    int deleteById(@Param("id") Long id);
}
