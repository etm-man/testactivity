package com.demo.flowable.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.PageReq;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.entity.SysDept;
import com.demo.flowable.mapper.SysDeptMapper;
import com.demo.flowable.req.dept.DeptSaveReq;
import com.demo.flowable.res.dept.DeptRes;
import com.demo.flowable.service.SysDeptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<DeptRes> listAll() {
        return lambdaQuery().orderByAsc(SysDept::getSort).list()
                .stream().map(this::toRes).toList();
    }

    @Override
    public PageResult<DeptRes> pageDepts(PageReq req) {
        IPage<SysDept> page = lambdaQuery().orderByAsc(SysDept::getSort)
                .page(new Page<>(req.getPageNum(), req.getPageSize()));
        return PageResult.of(page.convert(this::toRes));
    }

    @Override
    public Map<Long, String> getDeptNameMap(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return listByIds(ids).stream()
                .collect(Collectors.toMap(SysDept::getId, SysDept::getName, (a, b) -> a));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDept(DeptSaveReq req) {
        long exists = lambdaQuery().eq(SysDept::getCode, req.getCode()).count();
        if (exists > 0) {
            throw new BusinessException("部门编码已存在");
        }
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(req, dept);
        if (dept.getSort() == null) {
            dept.setSort(0);
        }
        save(dept);
        log.info("新增部门: id={}, name={}", dept.getId(), dept.getName());
        return dept.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDept(Long id, DeptSaveReq req) {
        SysDept dept = getById(id);
        if (dept == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "部门不存在");
        }
        dept.setName(req.getName());
        dept.setCode(req.getCode());
        dept.setSort(req.getSort());
        dept.setRemark(req.getRemark());
        updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDept(Long id) {
        removeById(id);
    }

    private DeptRes toRes(SysDept dept) {
        DeptRes res = new DeptRes();
        BeanUtils.copyProperties(dept, res);
        return res;
    }
}
