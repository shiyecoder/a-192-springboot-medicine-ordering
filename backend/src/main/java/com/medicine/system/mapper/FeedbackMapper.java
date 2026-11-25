package com.medicine.system.mapper;

import com.medicine.system.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 售后反馈数据访问接口
 */
@Mapper
public interface FeedbackMapper {
    /** 查询反馈列表 */
    List<Feedback> findList(@Param("userId") Long userId, @Param("status") Integer status, @Param("type") Integer type);
    /** 根据ID查询 */
    Feedback findById(@Param("id") Long id);
    /** 新增反馈 */
    int insert(Feedback feedback);
    /** 审核反馈 */
    int audit(@Param("id") Long id, @Param("status") Integer status);
    /** 回复反馈 */
    int reply(@Param("id") Long id, @Param("replyContent") String replyContent, @Param("status") Integer status);
    /** 删除反馈 */
    int deleteById(@Param("id") Long id);
}
