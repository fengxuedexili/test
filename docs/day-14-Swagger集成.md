# Day 14 · Swagger / OpenAPI 接口文档集成

> 目标：后台 CMS 与前台只读接口都能在 Swagger UI 中按分组浏览、带中文说明，并支持 JWT 调试；生产环境保持关闭。

## 1. 访问方式

| 入口 | 地址 | 说明 |
|---|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html`（或 `/swagger-ui/index.html`） | 原生 UI，右上角可切换分组 |
| OpenAPI JSON（全部） | `http://localhost:8080/v3/api-docs` | 默认分组 |
| OpenAPI JSON（后台） | `http://localhost:8080/v3/api-docs/cms-admin` | 35 个路径 |
| OpenAPI JSON（前台） | `http://localhost:8080/v3/api-docs/site-api` | 14 个路径 |
| 分组配置 | `http://localhost:8080/v3/api-docs/swagger-config` | 供 UI 读取分组列表 |

分组（UI 下拉）：

1. 全部接口（default）
2. 前台只读 API（/api/site）
3. 后台管理 API（/cms）

## 2. 技术方案与依赖

| 项 | 结论 |
|---|---|
| 文档框架 | `springdoc-openapi-starter-webmvc-ui` **2.8.16**（`pom.xml` 统一版本） |
| knife4j | **已移除**（4.5.0 与 springdoc 2.8.16 不兼容，见踩坑）；改用原生 Swagger UI |
| 注解依赖 | `ruoyi-cms` 增加 `springdoc-openapi-starter-webmvc-ui`（`scope=provided`），仅用于编译 `@Tag/@Operation`，运行时由 `ruoyi-admin` 提供 |
| 产物体积 | 移除 knife4j 后 `site-server.jar` 从 86.9 MB 降至 **83.3 MB** |

## 3. 配置

### 3.1 `SwaggerConfig`（`ruoyi-admin`）

- `OpenAPI`：标题「site 官网接口文档」、版本取 `ruoyi.version`、描述说明登录与 Authorize 使用方式。
- 安全方案：`Authorization`，类型 `HTTP + bearer + JWT`，Swagger UI 的 Authorize 只需填 **token 本身**（自动补 `Bearer `）。
- 分组 Bean：
  - `cmsAdminApi()`：`group=cms-admin`，`pathsToMatch("/cms/**")`
  - `siteApi()`：`group=site-api`，`pathsToMatch("/api/site/**")`
- 分组**不使用 `packagesToScan`**：fat jar 下扫描依赖模块包会得到空文档（见踩坑）。

### 3.2 `application.yml`

```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    enabled: true
    path: /swagger-ui.html
    tags-sorter: alpha
  group-configs:
    - group: 'default'
      display-name: '全部接口'
      paths-to-match: '/**'
```

### 3.3 `application-prod.yml`

```yaml
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

生产同时由 Nginx 对 `/swagger-ui`、`/v3/api-docs`、`/druid` 返回 404（见 `deploy/nginx/site.conf`）。

## 4. 注解规范

| 注解 | 位置 | 作用 |
|---|---|---|
| `@Tag(name, description)` | 控制器类 | 中文分组名，如「后台-产品管理」 |
| `@Operation(summary, description)` | 方法 | 接口一句话说明与补充（参数/业务码） |
| `@SecurityRequirements` | 前台只读控制器类 | 显式声明无需鉴权（文档中不显示锁） |

已覆盖 18 个 CMS 控制器：

- 后台（9）：栏目、Banner、线索、文章、单页、门店、看板、系列、产品
- 前台（9）：线索、文章、门店、栏目、轮播、产品、站点配置、单页、SEO

说明：RuoYi 系统自带接口（`com.ruoyi.web.controller`）仍在「全部接口」分组中，未逐一补注解。

## 5. 调试流程

1. 打开 `http://localhost:8080/swagger-ui.html`
2. 右上角选择「后台管理 API（/cms）」
3. 先调用 `/login`（`{"username":"admin","password":"admin123","code":"...","uuid":"..."}`）
4. 复制返回的 `token`
5. 点击右上角 **Authorize**，粘贴 token（不要带 `Bearer `）
6. 再调用 `/cms/**` 接口即可带上 `Authorization: Bearer <token>`

> 验证码开启时，`code/uuid` 可从登录页或 `/captchaImage` 获取；本地调试也可临时关闭验证码。

## 6. 验证记录（2026-11-30）

| # | 检查项 | 结果 |
|---|---|---|
| 1 | `mvn -q -DskipTests clean package` | 成功，jar 83.3 MB |
| 2 | 后端启动 | 4 秒就绪 |
| 3 | `/v3/api-docs/swagger-config` | 3 个分组：default / site-api / cms-admin |
| 4 | `/v3/api-docs/cms-admin` | 35 个路径，9 个后台 Tag |
| 5 | `/v3/api-docs/site-api` | 14 个路径，9 个前台 Tag |
| 6 | 安全方案 | `components.securitySchemes = Authorization` |
| 7 | 前台接口鉴权标记 | 操作级 `security: []`（不需要 token） |
| 8 | 示例摘要 | `/cms/product/list` → 「分页查询产品」，Tag「后台-产品管理」 |
| 9 | `/swagger-ui.html`、`/swagger-ui/index.html`、`/v3/api-docs` | 均 200 |
| 10 | 冒烟回归（`-SkipAdmin`） | PASS 17 / FAIL 0 / WARN 0 |

## 7. 踩坑记录

| 问题 | 原因 | 解决 |
|---|---|---|
| 启用 `knife4j.enable=true` 后所有文档 500 | knife4j 4.5.0 调用 `SpringDocConfigProperties.getGroupConfigs()`，springdoc 2.8.16 已改签名 → `NoSuchMethodError` | 移除 knife4j 依赖与配置，使用原生 Swagger UI |
| 分组文档 `paths={}` | `GroupedOpenApi.packagesToScan` 在 Spring Boot fat jar 中扫描依赖模块失败 | 只用 `pathsToMatch("/cms/**")` / `("/api/site/**")` 按路径分组 |
| 启动报 `Unresolved compilation problems: import io.swagger cannot be resolved` | `ruoyi-cms` 编译期无 Swagger 注解依赖，IDE 增量编译残留错误 class | 给 `ruoyi-cms` 加 `springdoc-openapi-starter-webmvc-ui`（provided），并 `mvn clean package` 清掉残留 |
| 文档里前台接口也带锁 | 全局 `SecurityRequirement` 默认应用到所有操作 | 前台控制器加 `@SecurityRequirements`，操作级输出 `security: []` |
| 生产误暴露文档 | 开发配置默认开启 | `application-prod.yml` 关闭 + Nginx 404 兜底 |

## 8. 后续可做

- 用 `/v3/api-docs/cms-admin` 生成前端/测试的 OpenAPI 文件，纳入接口契约仓库。
- 给核心请求体补充 `@Schema(description=...)`（产品 JSON 字段、线索表单）。
- CI 增加「文档可生成」检查：启动后断言两个分组路径数 > 0。
- 若需要增强 UI（离线文档、调试增强），需选用与 springdoc 2.8.x 兼容的 knife4j 版本，先验证 `getGroupConfigs` 签名。
