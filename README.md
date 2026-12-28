# Leaf System

Leaf System 是一套基于 Spring Boot 3 的后台管理系统后端工程，采用 Maven 多模块组织。项目围绕 RBAC 权限、菜单与组织管理、系统配置、消息通知、定时任务、代码生成和运维监控等后台通用能力展开。

管理端前端项目：[LiuYF-code/leaf-ui-vue3](https://github.com/LiuYF-code/leaf-ui-vue3/)

> 当前仓库为后端工程，不包含管理端前端源码。初始化菜单数据中保留了前端路由信息，页面项目请访问上方的前端仓库。

演示地址: 

http://39.106.54.126:8081/

http://leaf.iamliuyf.cn:8081

账号: zhangsan

密码: test

## 一、系统截图

<table>
   <tr>
    <td align="center" width="50%" colspan="2"><a href="imgs/home.png"><img src="imgs/home.png" alt="系统截图 home" width="100%" /></a></td>
  </tr>
  <tr>
    <td align="center" width="50%"><a href="imgs/1.png"><img src="imgs/1.png" alt="系统截图 1" width="100%" /></a></td>
    <td align="center" width="50%"><a href="imgs/2.png"><img src="imgs/2.png" alt="系统截图 2" width="100%" /></a></td>
  </tr>
  <tr>
    <td align="center" width="50%"><a href="imgs/3.png"><img src="imgs/3.png" alt="系统截图 3" width="100%" /></a></td>
    <td align="center" width="50%"><a href="imgs/4.png"><img src="imgs/4.png" alt="系统截图 4" width="100%" /></a></td>
  </tr>
  <tr>
    <td align="center" width="50%"><a href="imgs/5.png"><img src="imgs/5.png" alt="系统截图 5" width="100%" /></a></td>
    <td align="center" width="50%"><a href="imgs/6.png"><img src="imgs/6.png" alt="系统截图 6" width="100%" /></a></td>
  </tr>
  <tr>
    <td align="center" width="50%"><a href="imgs/7.png"><img src="imgs/7.png" alt="系统截图 7" width="100%" /></a></td>
    <td align="center" width="50%"><a href="imgs/8.png"><img src="imgs/8.png" alt="系统截图 8" width="100%" /></a></td>
  </tr>
</table>


## 二、功能特性

- **认证与会话**：账号密码登录、图形验证码、加密 Cookie 令牌、Redis 会话缓存、`tokenVersion` 会话失效机制。
- **权限管理**：用户、角色、菜单、权限标识、部门、岗位及用户角色关系。
- **系统管理**：系统配置、数据字典、字典项、系统消息与接收范围、更新日志。
- **任务调度**：基于 Quartz 的定时任务管理、启停、立即执行和执行日志。
- **开发辅助**：读取数据库表及字段、维护生成配置、使用 Pebble 模板生成并下载前后端 CRUD 代码。
- **运维能力**：服务器、CPU、内存信息，Redis 监控，应用日志查询、删除与重命名，文件上传。
- **基础组件**：统一响应模型、全局异常处理、参数校验、AES/RSA 加解密、Redis 工具、邮件工具、Redisson 分布式锁。

## 三、技术栈

| 分类 | 技术 |
| --- | --- |
| 运行框架 | Spring Boot 3.5.3、Spring MVC、Spring AOP、Validation |
| 数据访问 | MyBatis-Plus 3.5.8、MyBatis XML、HikariCP |
| 数据库 | MySQL 8、`mysql-connector-java` 8.0.29 |
| 缓存与锁 | Spring Data Redis、Lettuce、Redisson 4.8.0 |
| 定时任务 | Quartz 2.5.0 |
| 模板与工具 | Pebble 4.1.0、Hutool Captcha 5.8.44、Apache Commons Lang 3.20.0、Lombok 1.18.42 |
| 邮件 | JavaMail 1.4.3 |
| 构建 | Maven 多模块、Spring Boot Maven Plugin |

## 四、项目结构

```text
leaf-system-master/
├── application/                  # 启动与打包模块，入口为 LeafApplication
├── leaf-system/                  # 系统核心模块：认证、业务功能与基础设施
│   └── src/main/
│       ├── java/leaf/system/
│       │   ├── aop/              # 分布式锁切面
│       │   ├── annotate/         # @LoginToken、@DistributedLock 等注解
│       │   ├── biz/              # 按业务域划分的 controller/service/mapper/domain
│       │   ├── config/           # Web、MyBatis、系统初始化等配置
│       │   ├── core/             # 登录用户、日志等核心类
│       │   ├── interceptor/      # API 与页面拦截器
│       │   ├── model/            # ApiResponse、当前用户、安全配置属性
│       │   └── util/             # 通用工具类
│       └── resources/
│           ├── mapper/           # MyBatis XML
│           └── ls/codetemplate/  # 代码生成模板
├── db/mysql/leaf.system.vue.sql  # MySQL 表结构与初始化数据
├── doc/                          # 数据库命名、登录版本等补充文档
├── resources/                    # 运行期上传文件与日志目录
├── application.yml               # 公共配置
├── application-dev.yml           # 开发环境配置
├── application-prod.yml          # 生产环境配置
└── pom.xml                       # Maven 聚合工程
```

## 五、快速开始

### 1.环境要求

| 组件  | 要求                                                    |
| ----- | ------------------------------------------------------- |
| JDK   | JDK 21。                                                |
| MySQL | MySQL 8.x，初始化脚本使用 `utf8mb4_0900_ai_ci` 排序规则 |
| Redis | Redis，用于登录会话、权限缓存、验证码和部分业务缓存     |

### 2. 初始化数据库

选中 `leaf.system.vue` 数据库并导入 `db/mysql/leaf.system.vue.sql`。

脚本包含 17 张 `sys_*` 系统表以及演示用户、角色、菜单、配置等初始化数据。初始化数据自带演示账号，例如 `system / system`，仅用于本地验证；导入后应修改密码或清理演示账号。初始化配置默认启用了后台登录验证码（`ls-enableBackendLoginValid = 1`）。

### 3. 配置运行环境

默认激活 `dev` Profile，公共配置位于项目根目录：

| 文件 | 用途 |
| --- | --- |
| `application.yml` | 默认 Profile、静态资源、MyBatis-Plus、上传大小等公共配置 |
| `application-dev.yml` | 开发环境数据源、Redis、Quartz、邮件、AES/RSA 示例配置 |
| `application-prod.yml` | 生产环境配置；RSA 密钥必须从环境变量读取 |

开发配置默认按以下方式连接，请根据本机环境调整：

- 服务端口：`8081`
- MySQL：`127.0.0.1:3307`，数据库名 `leaf.system.vue`
- Redis：`127.0.0.1:6379`
- 静态资源、上传文件与日志目录：相对当前工作目录的 `./resources/`

生产环境至少应设置 `application-prod.yml` 中声明的安全变量，并使用独立的数据库、Redis、邮箱和密钥配置：

| 环境变量 | 说明 |
| --- | --- |
| `LS_AES_KEY` | AES 密钥；生产配置提供占位默认值，正式环境必须显式覆盖 |
| `LS_RSA_PUBLIC_KEY` | RSA 公钥 PEM，生产配置没有默认值 |
| `LS_RSA_PRIVATE_KEY` | RSA 私钥 PEM，生产配置没有默认值 |

数据库、Redis、邮箱等连接信息可以通过修改对应 Profile 文件配置，也可以使用 Spring Boot 支持的环境变量覆盖，例如 `SPRING_DATASOURCE_URL`、`SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD`、`SPRING_MAIL_USERNAME`、`SPRING_MAIL_PASSWORD`。不要把真实密码、私钥或邮箱授权码提交到版本库。

如果前后端分开部署并跨域访问，按需将 `leaf.global.cors` 设为 `true`；同源反向代理部署可保持 `false`。

### 4. 构建与启动

也可以直接运行 `leaf.application.LeafApplication`。无论使用 IDE 还是 JAR，都建议将项目根目录作为工作目录，因为 `application.yml`、`application-dev.yml`、上传目录和日志目录都以当前工作目录为基准解析。

如果已将管理端 Vue 构建产物放入根目录的 `resources/`，可以直接访问 `http://localhost:8081/backend/home`。后端已为 `/backend/**` 配置 Vue History 路由回退，直接打开或刷新前端路由时会返回 `resources/index.html`。

### 5.配置说明

| 配置键 | 默认值/说明 |
| --- | --- |
| `spring.profiles.active` | `dev`，决定加载哪个环境文件 |
| `server.port` | `8081` |
| `spring.datasource.*` | MySQL 连接池和数据源配置 |
| `spring.redis.*` | Redis 及 Lettuce 连接池配置 |
| `leaf.systemCode` | `leaf-system`，用作 Redis Key 的系统前缀 |
| `leaf.debug` | `true`，开发模式下不落盘保存启动日志 |
| `leaf.resource` | `/resources/`，日志等运行期目录的相对位置 |
| `spring.web.resources.static-locations` | 静态资源映射到 `file:./resources/` |
| `leaf.global.cors` | `false`，全局跨域开关 |
| `leaf.validateCode.duration` | `600` 秒，验证码有效期 |
| `spring.servlet.multipart.*` | 单文件和请求总大小均为 `-1`，表示不限制，生产环境应配合网关或反向代理限制 |
| `spring.quartz.job-store-type` | `memory`，Quartz 调度器使用内存 JobStore |

## 六、业务逻辑说明

### 1.认证与权限

**权限校验**

- 受保护接口使用 `@LoginToken` 标注；需要细粒度权限时同时指定 `permissionKey`。
- 拦截器只检查处理器方法上的注解。新增需要登录的接口时必须显式添加 `@LoginToken`，否则该接口不会进入登录校验。
- 权限标识存放在菜单表中，并通过用户角色关联得到；角色 ID 为 `1` 的超级管理员直接放行全部权限。
- 会话同时校验 Cookie 内令牌、过期时间、用户禁用状态、Redis 中的角色权限缓存以及数据库中的 `tokenVersion`。
- 修改密码、禁用用户等操作会递增 `tokenVersion`，使旧令牌失效。相关说明见 `doc/登录.md`。
- 未登录时 HTTP 状态码为 `403`，响应体中的 `code` 为字符串 `"401"`；已登录但缺少权限时同样返回 HTTP `403`。

### 2.Vue History 路由回退配置说明

**背景**

前端采用 Vue Router 的 **History 模式**，路由路径由浏览器直接发起请求。当用户直接访问或刷新 `/backend/**` 这类前端路由时，请求会落到 Spring Boot 后端。由于后端不存在对应的 Controller 或静态资源，默认会返回 404 或空响应。

**解决方案**

在 Spring Boot 中通过 `WebMvcConfigurer#addViewControllers` 注册视图控制器，将前端路由路径统一 `forward` 到入口页 `index.html`，由 Vue Router 接管后续渲染。

**配置代码**

```
/**
 * Vue History 路由回退
 * 前端构建产物中的页面路由由 Vue Router 处理，直接访问或刷新
 * /backend/** 时统一返回入口页，避免后端因找不到静态资源而返回空响应。
 */
@Override
public void addViewControllers(ViewControllerRegistry registry) {
    registry.addViewController("/backend")
            .setViewName("forward:/index.html");
    registry.addViewController("/backend/**")
            .setViewName("forward:/index.html");
    registry.addViewController("/index")
            .setViewName("forward:/index.html");
}
```

**路径映射说明**

| 请求路径      | 处理方式                | 说明                         |
| :------------ | :---------------------- | :--------------------------- |
| `/backend`    | forward → `/index.html` | 匹配无尾斜杠的根路由         |
| `/backend/**` | forward → `/index.html` | 匹配所有子路由，覆盖刷新场景 |
| `/index`      | forward → `/index.html` | 兼容显式访问入口页           |

## 七、部署说明

- 开发配置文件包含示例数据库、Redis、邮箱和 AES/RSA 密钥，必须全部替换为独立的生产凭据。
- Quartz 使用内存 JobStore，任务定义和执行日志保存在 MySQL；多实例部署前应评估任务重复执行与调度一致性问题。

### 1.Linux启动脚本

**1.给脚本添加权限**

```
chmod +x start.sh stop.sh
```

**2. 启动应用：**

```
./start.sh
```

**3. 停止应用：**

```
./stop.sh
```

### 2.Nginx 客户端 IP 透传配置

**核心原则**

反向代理必须**覆盖写入** `X-Forwarded-For`，不能用追加模式。否则客户端自带的伪造头会被保留并传给后端。

**配置示例**

```nginx
server {
    listen 80;
    server_name example.com;

    location / {
        proxy_pass http://backend;

        # 关键：用 $remote_addr 覆盖，不是 $proxy_add_x_forwarded_for
        proxy_set_header X-Forwarded-For $remote_addr;
        proxy_set_header X-Real-IP $remote_addr;

        # 其他常用透传头
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header X-Forwarded-Port $server_port;
    }
}
```

### 3.可能存在问题

**1.生产环境没有安装fontconfig字体包或字体配置文件损坏**

```
Failure in @ExceptionHandler leaf.system.config.GlobalExceptionConfig#handleException(Exception)

java.lang.RuntimeException: java.lang.RuntimeException: Fontconfig head is null, check your fonts or fonts configuration
	at leaf.system.config.GlobalExceptionConfig.handleException(GlobalExceptionConfig.java:62)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.web.method.support.InvocableHandlerMethod.doInvoke(InvocableHandlerMethod.java:258)
	at org.springframework.web.method.support.InvocableHandlerMethod.invokeForRequest(InvocableHandlerMethod.java:191)
```

**异常链路：**

1. 前端请求验证码接口 `/system/api/ls/auth/getValidateCode`。

2. [SysAuthService.java (line 195)](D:/MyFile/ProjectSourceCode/LiuYF-code/leaf-system-master/leaf-system/src/main/java/leaf/system/biz/auth/service/SysAuthService.java:195) 调用 Hutool 的 `LineCaptcha.createImage()` 绘制验证码文字。

3. Hutool 底层使用 Java AWT/Java2D 绘制文字。日志中出现 `X11FontManager`，说明后端运行在 Linux、WSL 或 Linux 容器环境。

4. Java 无法读取有效的系统字体配置，于是在 `FontConfiguration.readFontConfigFile()` 处抛出：

   ```
   Fontconfig head is null, check your fonts or fonts configuration
   ```

5. 该异常先被 [GlobalExceptionConfig.java (line 62)](D:/MyFile/ProjectSourceCode/LiuYF-code/leaf-system-master/leaf-system/src/main/java/leaf/system/config/GlobalExceptionConfig.java:62) 捕获。因为当前 `leaf.debug=true`，处理器内部又执行了 `throw new RuntimeException(e)`，Spring 因此记录：

   ```
   Failure in @ExceptionHandler GlobalExceptionConfig#handleException(Exception)
   ```

**解决方案：**

Ubuntu/Debian：

```
sudo apt-get update
sudo apt-get install -y fontconfig fonts-dejavu-core
fc-cache -fv
fc-list
```

CentOS 7：

```
yum install -y fontconfig dejavu-sans-fonts
fc-cache -fv
```

CentOS Stream 8/9：

```
dnf install -y fontconfig dejavu-sans-fonts
fc-cache -fv
```