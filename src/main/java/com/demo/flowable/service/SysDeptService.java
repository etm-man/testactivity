package com.demo.flowable.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.demo.flowable.common.result.PageReq;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.entity.SysDept;
import com.demo.flowable.req.dept.DeptSaveReq;
import com.demo.flowable.res.dept.DeptRes;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 部门服务。
 */
public interface SysDeptService extends IService<SysDept> {

    /**
     * 查询所有部门（按 sort 排序）。
     */
    List<DeptRes> listAll();

    /**
     * 分页查询部门。
     */
    PageResult<DeptRes> pageDepts(PageReq req);

    /**
     * 批量获取部门名称映射（id -> name），供其它服务填充关联名称。
     */
    Map<Long, String> getDeptNameMap(Collection<Long> ids);

    /**
     * 新增部门。
     */
    Long createDept(DeptSaveReq req);

    /**
     * 编辑部门。
     */
    void updateDept(Long id, DeptSaveReq req);

    /**
     * 删除部门。
     */
    void deleteDept(Long id);
}
