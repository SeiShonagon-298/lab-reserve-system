# 校园实验室预约管理系统

Web 应用开发课程设计项目，B/S 架构，面向学生与管理员两类角色，覆盖用户管理、实验室管理、预约申请、预约审核、查询统计与系统管理六个模块。共 12 条页面路由、11 个业务页面、22 个 JSON 接口。

## 技术栈

| 层次 | 技术选型 | 说明 |
| --- | --- | --- |
| 语言与运行时 | Java 8（Amazon Corretto 1.8.0_514） | 编译目标 1.8 |
| 后端框架 | Spring Boot 2.7.18 | 内嵌 Tomcat 9.0.83，javax.servlet 命名空间 |
| 持久层 | MyBatis-Plus 3.5.5 | BaseMapper、分页插件、ReserveMapper.xml |
| 数据库 | MySQL 8.0（utf8mb4） | schema.sql 启动自动建表 |
| 视图层 | Thymeleaf 3.0 + Bootstrap 5 | 静态资源本地化，无需外网 |
| 构建工具 | Maven 3.6+ | 输出可执行 jar |

## 环境准备

1. 安装 JDK 8、Maven 3.6+、MySQL 8.0。IDEA 中 Project SDK = 1.8，Language level = 8，运行配置 JRE = 1.8。
2. 创建数据库 `lab_reserve_system`（字符集 utf8mb4），可执行 `sql/init.sql` 或直接依赖启动时的 `schema.sql` 自动建表。
3. 数据库连接配置见 `src/main/resources/application.yml`，本机默认 `root / 123456`，端口 `8080`；如端口被占用可修改 `server.port`。
4. 若本机设置了代理，需将 `127.0.0.1`、`localhost` 设为直连（NO_PROXY），避免本地访问被代理拦截。

## 启动方式

**方式一：打包后独立运行（推荐，答辩演示方式）**

```bash
mvn clean package
java -jar target/lab-reserve-system-1.0.0.jar
```

启动日志出现 `Tomcat started on port(s): 8080` 与 `Started LabReserveApplication` 即成功。

**方式二：Maven 运行**

```bash
mvn spring-boot:run
```

确保 Maven Runner 的 JRE 为 1.8。

**方式三：IDEA 运行**

直接运行 `LabReserveApplication.main()`。

启动后访问 http://localhost:8080/login 。初始化管理员账号 `admin` / `123456`，由 `DataInitializer` 在首次启动时写入，同时写入 4 间演示实验室（计算机组成原理、软件工程、网络工程、嵌入式系统）。

## 统一契约（成员6 基础框架）

- 所有 JSON 接口统一返回 `R(code / msg / data)`，`code=0` 为成功；业务失败时 HTTP 状态码仍为 200，前端按 `code` 判定成败并直接展示 `msg`。
- 分页数据统一包含 `records / total / page / size`，`page` 缺省 1，`size` 缺省 10、上限 100。
- `ErrorCode` 枚举集中定义 14 个错误码（0、1001~1003、2001~2003、3001~3007），`BizException` 与 `GlobalExceptionHandler` 统一兜底异常。
- `LoginInterceptor` 对会话登录态、账号状态与 `/admin/` 角色前缀统一校验；每次请求回查账号状态，禁用即时返回 2002；区分页面重定向与异步 JSON（带 `X-Requested-With` 头）双通道，OPTIONS 预检放行。
- 页面路由由 `PageController` 统一登记，`/admin/stat/page` 与 `/reserve/my/page` 与 JSON 接口 `/admin/stat`、`/reserve/my` 解耦。

## 目录结构

```text
pom.xml                          Maven 依赖与构建配置
sql/init.sql                     建库与初始化脚本
src/main/java/.../common         R、ErrorCode、BizException、GlobalExceptionHandler、BaseController
src/main/java/.../config         WebConfig、MybatisPlusConfig、AppConfig
src/main/java/.../interceptor    LoginInterceptor、LoginUser
src/main/java/.../controller     PageController 及各业务 Controller
src/main/java/.../service        业务逻辑（冲突校验、状态机、审核与统计等）
src/main/java/.../mapper         MyBatis-Plus Mapper 与 XML
src/main/resources/application.yml   数据源、端口与初始化账号配置
src/main/resources/schema.sql        启动自动建表脚本
src/main/resources/templates/         Thymeleaf 页面与 fragments/layout.html
src/main/resources/static/            Bootstrap 本地库、app.css、common.js
```

## 小组分工

| 成员 | 负责内容 | 配套任务 |
| --- | --- | --- |
| 成员1 | 用户与权限（注册登录、会话、拦截器回查） | 缺陷修复牵头、答辩讲稿 |
| 成员2 | 实验室管理（增删改查、名称唯一、删除限制、停用） | 总体架构、接口文档、报告书汇总 |
| 成员3 | 预约核心（提交、冲突校验、状态机、取消、占用时段） | 数据库 E-R、建表与测试数据 |
| 成员4 | 预约审核 + 统计（审核、统计接口与口径） | 页面原型设计 |
| 成员5 | 操作日志 + 用户管理接口 | 测试用例、接口/并发/兼容测试与复测 |
| 成员6（杜要辉） | 基础框架（统一返回体、全局异常、拦截器、公共样式）、整合联调、打包部署 | 演示视频、GitHub 仓库 |

## 已知限制

- 不含通知推送、门禁与监控硬件对接、设备台账与耗材管理、缓冲间隔、HTTPS 与线上部署。
- 项目未附单元测试套件，质量保障以端到端接口与页面回归测试完成。
- 数据库密码与初始化管理员密码为课程演示配置，正式使用前请修改。
