package com.demo.flowable.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.demo.flowable.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDept extends BaseEntity {

    /** 部门名称 */
    private String name;

    /** 部门编码（唯一） */
    private String code;

    /** 排序 */
    private Integer sort;

    /** 备注 */
    private String remark;
}
