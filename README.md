# la-module-system

la 框架的**后台管理模块**，Maven 坐标 `com.kylin:la-system`。

提供用户、角色、菜单、部门、岗位、字典、系统配置、登录认证、操作日志、登录日志、省市区、日志检索等后台基础能力。

> 📖 **框架整体的快速上手、约定速查、4.0 变更说明，全部在 [`la-parent/README.md`](../la-parent/README.md)。**
> 本文档只讲这个模块自己的东西。第一次接触 la 框架请先读 la-parent 的 README。

---

## 版本兼容矩阵

| `la-system` | 依赖的 `la-parent` | Spring Boot | JDK | 状态 |
|---|---|---|---|---|
| `4.0.x` / `4.0.0-SNAPSHOT` | `4.0.x` | 3.2.5 | 17 | **当前开发主线** |
| `3.3.0` / `3.3.0-SNAPSHOT` | `3.1.x` | 2.7.x | 8 | 维护中，仅安全 hotfix |
| `3.2.x` / `3.2.0-SNAPSHOT` | `3.0.x` | 2.7.x | 8 | 维护中，仅安全 hotfix |

跨行组合未经验证，不要混用。

> ⚠️ `3.2.x` 与 `3.3.0` 是**并行维护**的两条分支，不是线性演进关系 ——
> `3.2.x` 在被视为"旧版本"之后仍收到过晚至 2025 年中的补丁。
> 典型例子：`3.2.x` 独有一个"万能密码"后门（配置项 `la.system.supperPassword`，
> 配上之后任何账号用这个密码都能登录），`3.3.0` 和 `4.0.x` 里都不存在。
> **如果你的项目在用 3.2.x，务必确认宿主应用没有配置这个值。**

---

## 引入方式

这是一个**库**，不是可独立启动的应用 —— 不带 `application.yml`，需要宿主应用提供全部配置。

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-system</artifactId>
    <version>4.0.0-SNAPSHOT</version>
</dependency>
```

启动类需要显式扫描 `com.kylin.system` 包，并排除模块自带的 `SystemApplication`
（它自己也是 `@SpringBootApplication`，被当成普通组件扫进来会出问题）：

```java
@SpringBootApplication
@MapperScan(basePackages = {"com.kylin.system.mapper", "com.yourcompany.mapper"})
public class YourApplication {

    public static void main(String[] args) {
        SpringApplication.run(YourApplication.class, args);
    }

    @Configuration
    @ComponentScan(
            basePackages = {"com.kylin.system"},
            excludeFilters = @ComponentScan.Filter(
                    type = FilterType.ASSIGNABLE_TYPE, classes = {SystemApplication.class}))
    public static class SystemConfig {
    }
}
```

完整的 `application.yml` 样例、数据库初始化、第一个管理员账号的创建方式，
见 [`la-parent/README.md` §4 快速上手](../la-parent/README.md#4-快速上手从零跑起一个-40-项目)。

---

## 数据库

建表由 **Flyway** 管理，迁移脚本打在 jar 里（`classpath:db/migration`），应用启动时自动执行：

- `V2026.09.06.001__system_baseline.sql` — 16 张 `sys_*` 表（**只有表结构，不含种子数据**）

涉及的表：`sys_user`、`sys_role`、`sys_menu`、`sys_dept`、`sys_post`、`sys_config`、
`sys_dict_type`、`sys_dict_data`、`sys_notice`、`sys_region`、`sys_oper_log`、`sys_logininfor`、
`sys_user_role`、`sys_role_menu`、`sys_role_dept`、`sys_user_post`。

> 4.0 起已删除过期的手工维护脚本 `doc/sql/la.sql`，不要再找它。

---

## 接口一览

| Controller | 路径前缀 | 说明 |
|---|---|---|
| `SysLoginController` | `/`（含 `/auth/login`、`/code`） | 登录、登出、验证码、获取用户信息/路由 |
| `SysUserController` | `/user` | 用户管理，含重置密码、导入导出 |
| `SysRoleController` | `/role` | 角色管理，含数据权限分配 |
| `SysMenuController` | `/menu` | 菜单管理（树形） |
| `SysDeptController` | `/dept` | 部门管理（树形） |
| `SysPostController` | `/post` | 岗位管理 |
| `SysDictTypeController` | `/dict/type` | 字典类型 |
| `SysDictDataController` | `/dict/data` | 字典数据 |
| `SysConfigController` | `/config` | 系统参数配置 |
| `SysNoticeController` | `/notice` | 通知公告 |
| `SysRegionController` | `/region` | 省市区（树形） |
| `SysOperlogController` | `/operlog` | 操作日志 |
| `SysLogininforController` | `/logininfor` | 登录日志 |
| `LogSearchController` | `/system/logsearch` | 日志检索 / 链路追踪（4.0 新增） |

### 权限码

命名规则 `system:<实体>:<动作>`，动作为 `list`/`query`/`add`/`edit`/`remove`/`export`/`import`/`reset`。

完整清单（56 个）：

```
system:config
system:dept:{list,query,add,edit,remove}
system:dict:{list,query,add,edit,remove}
system:dict:data:{query,add,edit,remove}
system:logininfor:{list,remove,export}
system:logsearch:list
system:menu:{list,query,add,edit,remove}
system:notice:{list,query,add,edit,remove}
system:operlog:{list,remove,export}
system:post:{list,query,add,edit,remove,export}
system:region:{list,query,add,edit,remove}
system:role:{list,query,add,edit,remove,export}
system:user:{list,query,add,edit,remove,export,import,reset}
```

权限码要在 `sys_menu` 表里有对应记录（`menu_type='3'`，`perms` 列填权限码）才会生效。

---

## 模块特有的机制

### 登录扩展

新增一种登录方式（短信验证码、微信登录等）不需要改登录入口代码 ——
实现 `LoginHandler` 接口，`LoginHandlerFactory` 会在 `@PostConstruct` 时按 `grantType` 自动注册。

现有实现：`PasswordLoginHandler`（请求体 `grant_type=password`）。

登录请求体的字段名是 `grant_type`（下划线）/`username`/`password`/`code`/`uuid`，
成功返回 `access_token` 和 `expires_time`。**验证码是强制校验的**，
本地冒烟可以用验证码测试旁路（见下文），完整示例见
[`la-parent/README.md` §4.7](../la-parent/README.md#47-启动并验证)。

### 权限解析

`StpInterfaceImpl` 实现 Sa-Token 的 `StpInterface`：

- **管理员（`userId == 1`）**：权限 = `sys_menu` 表中所有非空 `perms` 的并集。
  **注意不是通配符** —— 空的 `sys_menu` 意味着管理员也没有任何权限，所有接口都会 403。
- **普通用户**：按角色查权限，结果缓存在 Redis（key `token:role-find-permission:<roleKey>`，30 天）。
  **改了角色的菜单授权后要清这个缓存**，否则不生效（`SysRoleController` 里已有对应处理）。

### 操作日志落库

`la-common-log` 只提供一个不落库的占位实现，**真实的 `AsyncLogService` 实现在本模块里**。
如果你的项目不引 `la-system`，需要自己实现一个，否则 `@Log` 注解记录的日志不会入库。

### 验证码测试旁路

见 [`la-parent/README.md` §8](../la-parent/README.md#8-配置项速查la)。
简单说：3.x 里写死的 `"kylin"` 后门在 4.0 改成了受控开关，
`prod` profile 下硬短路，且需要显式打开 + 显式配置码值 + 支持自动过期，触发时会打 WARN 日志并飞书告警。

### 日志检索 / 链路追踪（4.0 新增）

`LogSearchController` 提供三个接口（权限码统一为 `system:logsearch:list`）：

| 接口 | 说明 |
|---|---|
| `GET /system/logsearch/keyword` | 关键词全文检索日志 |
| `GET /system/logsearch/trace/{traceId}` | 按 traceId 查完整调用链 |
| `GET /system/logsearch/trace/{traceId}/logs` | 按 traceId 查关联日志 |

底层走 SkyWalking OAP 的 GraphQL，地址配在 `la.log-search.oap-graphql-url`。

> ⚠️ **OAP 把 GraphQL 里的 Duration 字符串按 UTC 解释。** 用本地时区格式化时间范围，
> 在 CST 下会整体偏移 8 小时，表现为"检索永远返回空"。本模块内部已按 `ZoneOffset.UTC` 处理，
> 如果你要自己扩展检索功能，注意别踩回去。
>
> 另外 OAP 有几秒的聚合延迟，刚产生的日志立刻搜是搜不到的，这是正常现象。

---

## 部署提示：合并服务，去掉 Nacos

早期版本是微服务形态（依赖 Nacos 做注册和配置）。小项目没有那么多服务器资源、
或者想用云厂商的容器按量计费，可以把后台服务和业务服务合成一个部署单元。

4.0 的宿主应用默认就是这种形态（见上面的"引入方式"）—— 直接引 `la-system` 依赖、
在启动类里扫描包即可，**不需要引入任何 Nacos 相关依赖**。

如果从 3.x 迁移过来，需要额外去掉这些依赖：

```xml
<exclusions>
    <exclusion>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    </exclusion>
    <exclusion>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
    </exclusion>
</exclusions>
```

---

## 其他文档

- [字典数据格式化功能说明.md](字典数据格式化功能说明.md)
