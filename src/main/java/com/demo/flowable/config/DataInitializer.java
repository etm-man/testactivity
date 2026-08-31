package com.demo.flowable.config;

import com.demo.flowable.common.constant.WfConstants;
import com.demo.flowable.entity.SysDept;
import com.demo.flowable.req.dept.DeptSaveReq;
import com.demo.flowable.req.user.UserSaveReq;
import com.demo.flowable.service.SysDeptService;
import com.demo.flowable.service.SysUserService;
import com.demo.flowable.service.WfIdentityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 演示数据初始化：用户组、部门、用户。
 *
 * <p>在 Flowable 引擎初始化完成（ACT_* 表已建）之后执行，幂等。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysDeptService deptService;
    private final SysUserService userService;
    private final WfIdentityService wfIdentityService;

    @Override
    public void run(ApplicationArguments args) {
        initGroups();
        initDepts();
        initUsers();
        log.info("演示数据初始化完成");
    }

    private void initGroups() {
        wfIdentityService.ensureGroup(WfConstants.GROUP_EMPLOYEE, "普通员工", "role");
        wfIdentityService.ensureGroup(WfConstants.GROUP_MANAGER, "部门经理", "role");
        wfIdentityService.ensureGroup(WfConstants.GROUP_HR, "人事", "role");
    }

    private void initDepts() {
        if (deptService.count() > 0) {
            return;
        }
        deptService.createDept(dept("研发部", "RND", 1));
        deptService.createDept(dept("人事部", "HR", 2));
    }

    private void initUsers() {
        if (userService.count() > 0) {
            return;
        }
        Long rnd = deptCode("RND");
        Long hr = deptCode("HR");
        createUser("admin", "系统管理员", rnd, WfConstants.GROUP_MANAGER);
        createUser("zhangsan", "张三", rnd, WfConstants.GROUP_EMPLOYEE);
        createUser("lisi", "李四", rnd, WfConstants.GROUP_MANAGER);
        createUser("wangwu", "王五", hr, WfConstants.GROUP_HR);
    }

    private void createUser(String username, String realName, Long deptId, String role) {
        UserSaveReq req = new UserSaveReq();
        req.setUsername(username);
        req.setPassword("123456");
        req.setRealName(realName);
        req.setDeptId(deptId);
        req.setRoleCode(role);
        req.setStatus(1);
        userService.createUser(req);
    }

    private DeptSaveReq dept(String name, String code, int sort) {
        DeptSaveReq req = new DeptSaveReq();
        req.setName(name);
        req.setCode(code);
        req.setSort(sort);
        return req;
    }

    private Long deptCode(String code) {
        SysDept dept = deptService.lambdaQuery().eq(SysDept::getCode, code).one();
        return dept == null ? null : dept.getId();
    }
}
