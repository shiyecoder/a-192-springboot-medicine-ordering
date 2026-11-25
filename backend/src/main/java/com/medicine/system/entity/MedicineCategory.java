package com.medicine.system.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 药品分类实体类
 */
@Data
public class MedicineCategory {
    /** 分类ID */
    private Long id;
    /** 分类名称 */
    private String categoryName;
    /** 父分类ID */
    private Long parentId;
    /** 排序 */
    private Integer sortOrder;
    /** 状态：0禁用 1正常 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 子分类列表（非数据库字段） */
    private List<MedicineCategory> children;
}
