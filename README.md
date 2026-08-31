# Flowable 标准化流程系统

基于 **Flowable 8** 构建的标准化、开箱即用的工作流系统，覆盖流程定义、流程实例、任务、历史、身份组织、审批、驳回、加减签等大多数常用能力。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| Java | 25 LTS |
| Spring Boot | 4.1.1 |
| Flowable | 8.0.0 |
| MyBatis-Plus | 3.5.17（`mybatis-plus-spring-boot4-starter`） |
| 数据库 | MySQL（dev / test / prod 均使用，本机 localhost:3306） |
| API 文档 | SpringDoc 3.1.0 |
| 构建 | Maven 3.9+ |

## 功能清单

- **流程定义**：部署（BPMN XML）、分页查询、挂起/激活、删除、XML、流程图（PNG）
- **流程实例**：启动、分页查询、挂起/激活、终止/删除、详情、高亮流程图
- **任务中心**：待办/已办、详情（变量/候选人/审批记录）、认领/取消认领、委派/解决、转办、加签/减签、完成（审批意见）
- **驳回**：基于 `ChangeActivityStateBuilder` 的退回（上一节点 / 发起人 / 指定节点）
- **历史数据**：历史实例、历史任务（含审批意见）、活动轨迹、变量
- **身份组织**：用户/部门/用户组（角色）管理，与 Flowable 身份表（ACT_ID_*）同步
- **统一基础设施**：统一响应 `R`、统一分页 `PageReq/PageResult`、全局异常、traceId 链路日志、JWT 认证、SpringDoc
- **示例业务**：请假审批流程（发起 → 部门经理审批 → 人事审批，支持驳回重提）

## 目录结构

```
src/main/java/com/demo/flowable
├── FlowableSystemApplication.java   启动类
├── common/        统一响应、分页、异常、traceId、JWT、常量、上下文
├── config/        配置类、拦截器、过滤器、数据初始化
├── entity/        业务实体（SysUser/SysDept/LeaveApply/WfApproveRecord）
├── mapper/        MyBatis-Plus Mapper
├── req/ res/      请求/响应对象（XxxReq / XxxRes）
├── service/       业务服务接口 + impl（含 Flowable 封装服务）
├── flowable/      监听器、委托类（驳回/结束监听）
└── controller/    REST 控制器
```

## 快速开始

```bash
# 1. 编译打包
mvn clean package -DskipTests

# 2. 运行（dev 环境连本机 MySQL：localhost:3306/flowable，root/root）
java -jar target/flowable-system-1.0.0.jar

# 或开发模式
mvn spring-boot:run
```

- 服务地址：`http://localhost:8080`
- Swagger UI：`http://localhost:8080/swagger-ui.html`
- 数据库：MySQL `flowable` 库（`jdbc:mysql://localhost:3306/flowable`，root/root），业务表由 `schema.sql` 初始化，Flowable 的 `ACT_*`/`FLW_*` 表由引擎自动创建

### 默认账号（密码均为 123456）

| 用户名 | 姓名 | 角色 |
| --- | --- | --- |
| admin | 系统管理员 | manager |
| zhangsan | 张三（发起人） | employee |
| lisi | 李四（部门经理） | manager |
| wangwu | 王五（人事） | hr |

> 鉴权默认开启（`app.auth-enabled=true`）：`/api/**` 除 `/api/auth/login` 外均需携带 `Authorization: Bearer <token>`，未认证由 `AuthFilter` 直接返回统一 401。如需快速体验可置为 `false`（X-User-Id 头模拟当前用户）。

## 请假流程演示（curl）

```bash
# 登录（张三）
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'

# 张三提交请假（X-User-Id 头模拟当前用户，demo 模式）
curl -X POST http://localhost:8080/api/leaves \
  -H "Content-Type: application/json" -H "X-User-Id: zhangsan" \
  -d '{"leaveType":"annual","days":3,"reason":"年假"}'

# 李四查看待办
curl "http://localhost:8080/api/tasks/todo" -H "X-User-Id: lisi"

# 李四审批通过（taskId 来自上一步）
curl -X POST http://localhost:8080/api/tasks/complete \
  -H "Content-Type: application/json" -H "X-User-Id: lisi" \
  -d '{"taskId":"<taskId>","result":"approve","opinion":"同意"}'

# 李四驳回（退回发起人）
curl -X POST http://localhost:8080/api/tasks/complete \
  -H "Content-Type: application/json" -H "X-User-Id: lisi" \
  -d '{"taskId":"<taskId>","result":"reject","opinion":"材料不全"}'

# 查看流程轨迹
curl "http://localhost:8080/api/history/<processInstanceId>/activities"
```

## 核心 API

| 模块 | 端点 |
| --- | --- |
| 认证 | `POST /api/auth/login`、`GET /api/auth/me` |
| 用户 | `GET/POST/PUT/DELETE /api/users` |
| 部门 | `GET/POST/PUT/DELETE /api/depts` |
| 用户组 | `GET/POST/DELETE /api/groups` |
| 流程定义 | `GET /api/process-definitions`、`POST /api/process-definitions/deploy`、`/{id}/xml`、`/{id}/diagram` |
| 流程实例 | `POST/GET /api/process-instances`、`/{id}/diagram` |
| 任务 | `/api/tasks/todo`、`/done`、`/complete`、`/reject`、`/transfer`、`/delegate`、`/add-sign` |
| 历史 | `/api/history/instances`、`/tasks`、`/{pid}/activities`、`/{pid}/variables` |
| 请假 | `POST/GET/DELETE /api/leaves` |

## 生产部署（MySQL）

1. 执行 `docs/mysql.sql` 建业务表。
2. Flowable 表首次由 `flowable.database-schema-update=true` 自动创建（生产建议改为用官方 SQL 脚本并在稳定后关闭自动更新）。
3. 通过环境变量注入配置：

```bash
java -jar flowable-system-1.0.0.jar \
  --spring.profiles.active=prod \
  --MYSQL_HOST=127.0.0.1 --MYSQL_PORT=3306 \
  --MYSQL_DB=flowable --MYSQL_USER=root --MYSQL_PASSWORD=xxx \
  --JWT_SECRET=<强随机密钥>
```

## 扩展点

- **监听器**：`flowable/listener/GlobalEventListener`（全局事件）、`flowable/delegate/LeaveEndListener`（流程结束回调）
- **驳回**：`WfTaskServiceImpl.rejectInternal`，默认回溯上一用户任务，也可指定 `targetActivityId`
- **加签/减签**：当前实现为候选人维护（简化版）；并行会签可用 BPMN 多实例（`multiInstanceLoopCharacteristics`）建模
- **鉴权**：`AuthFilter` 统一处理 JWT 校验并绑定 ScopedValue 用户上下文，未认证直接返回 401（无拦截器层）
