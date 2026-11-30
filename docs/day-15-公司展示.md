# Day 15 · 公司展示（历年成就 / 上下游供应商 / 产品创新）

> 目标：新增一个可运营的「公司实力」板块，集中展示历年成就、产业链上下游伙伴与产品创新，后台可视化维护、前台独立页面与导航入口。

## 1. 功能概览

| 端 | 入口 | 内容 |
|---|---|---|
| 前台 | `/company`（导航「公司实力」） | 数据概览、历年成就时间线、上游/下游伙伴卡片、产品创新卡片 |
| 后台 | 内容管理 → 公司展示（`/cms/company`） | 按类型/标题/状态筛选；新增/修改/删除；按类型动态表单 |
| 接口 | `GET /api/site/company` | 聚合返回 `achievements / upstream / downstream / innovations` |
| 后台接口 | `/cms/company/**` | 列表、详情、新增、修改、软删；权限 `cms:company:*` |

## 2. 数据模型

新表 `cms_company_item`（`sql/16-company-schema.sql`）：

| 字段 | 类型 | 说明 |
|---|---|---|
| `item_id` | bigint PK | 主键 |
| `type` | varchar(20) | `achievement` 历年成就 / `partner` 供应商 / `innovation` 产品创新 |
| `year` | varchar(8) | 年份（成就/创新） |
| `title` | varchar(128) | 标题 / 公司名称 |
| `subtitle` | varchar(255) | 副标题 / 合作领域 |
| `description` | varchar(1000) | 描述 |
| `image` | varchar(255) | 配图 / Logo |
| `link_url` | varchar(255) | 外链（伙伴官网，可选） |
| `partner_type` | char(1) | 1 上游 / 2 下游 |
| `sort` / `status` / `del_flag` | int / char | 排序、状态、软删 |

设计取舍：**单表 + 类型字段**而不是三张表，字段复用度高、后台只需一个 CRUD、前台一次聚合查询；后续新增类型（如「荣誉资质」「公益」）只加枚举与展示样式。

## 3. 后端实现

```
domain/CmsCompanyItem.java
domain/vo/SiteCompanyVo.java
mapper/CmsCompanyMapper.java + resources/mapper/cms/CmsCompanyMapper.xml
service/ICmsCompanyService.java + impl/CmsCompanyServiceImpl.java
controller/admin/CmsCompanyController.java
controller/site/SiteCompanyController.java
```

接口：

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/cms/company/list` | `cms:company:list` | 分页，支持类型/标题/年份/供应商方向/状态 |
| GET | `/cms/company/{itemId}` | `cms:company:query` | 详情 |
| POST | `/cms/company` | `cms:company:add` | 校验类型枚举与标题；默认排序 0 / 状态 0 / 伙伴默认上游 |
| PUT | `/cms/company` | `cms:company:edit` | 同上 |
| DELETE | `/cms/company/{itemIds}` | `cms:company:remove` | 软删 `del_flag='2'` |
| GET | `/api/site/company` | 匿名 | 只取 `status='0'`，按类型分组，伙伴按 `partner_type` 分流 |

排序：后台按类型顺序（成就→伙伴→创新）+ `sort` + 年份倒序；前台同类型 `sort asc, year desc`。

## 4. 后台菜单与页面

`sql/17-company-menu.sql`：

- 菜单 `3260`「公司展示」，组件 `cms/company/index`，权限 `cms:company:list`
- 按钮 `3261~3264`：查询/新增/修改/删除
- `content_ops(100)` 默认授权；执行后需**退出重新登录**才会出现菜单

页面 `site-admin/src/views/cms/company/index.vue`：

- 列表：类型标签、年份/方向、图片或 Logo、标题、副标题、排序、状态、更新时间
- 弹窗按类型切换字段：
  - 成就/创新：年份、标题、副标题、配图、描述
  - 供应商：公司名称、合作领域、上游/下游、Logo、官网链接、描述
- 图片复用 `image-upload`（上传至 `/profile`）

## 5. 前台页面

`site-web/src/views/CompanyView.vue`：

1. **数据概览**：成就数、产业链伙伴数、创新数
2. **历年成就**：左侧年份 + 竖轴时间线，右侧标题/副标题/描述/可选配图
3. **上下游供应商**：上游、下游两组卡片；无 Logo 时显示公司首字占位；有外链新窗口打开
4. **产品创新**：三列卡片，配图或年份渐变占位，年份标签 + 副标题 + 描述
5. 响应式：≤900px 单列、时间线缩窄

其他改动：

- 路由 `/company`，`meta.title=公司实力`
- 顶部导航在「产品中心」后新增「公司实力」
- `api/site.js` 新增 `getCompany()`
- sitemap 增加 `/company`
- 冒烟脚本新增 `company display` 接口与 `web company` 页面检查

## 6. 演示数据

`sql/18-company-demo.sql`（仅开发）：

- 成就 6 条（2019–2025：绿色工厂、红点奖、实验室、CNAS、专利奖、高企）
- 供应商 6 条（上游：博世传感器/万华化学/宝钢；下游：京东/苏宁/顺丰）
- 产品创新 4 条（大吸力风道、蒸汽自清洁 2.0、零冷水恒温、烹饪中心联动）

## 7. 验证记录（2026-11-30）

| # | 检查项 | 结果 |
|---|---|---|
| 1 | 导入 16/17/18 | 表创建；菜单 3260–3264；数据 16 条（6/6/4） |
| 2 | `GET /api/site/company` | 200；achievements=6、upstream=3、downstream=3、innovations=4 |
| 3 | 首条数据 | 2025 入选国家级绿色工厂 / 博世传感器 / 24m³/min 大吸力风道 |
| 4 | 后台列表（admin） | total=16 |
| 5 | 新增 → 修改 → 删除 | 均 200；修改后标题/排序生效；删除后列表不可见 |
| 6 | 测试数据清理 | 硬删 item_id=17，恢复 16 条 |
| 7 | `content` 账号 | `getRouters` 含 `cms/company/index`；列表接口 200 |
| 8 | 前端构建 | `site-web` 产出 `CompanyView-*.js`；`site-admin` Build complete |
| 9 | 页面 | `/company` 200；后台 5174 200 |
| 10 | 一键冒烟 | **PASS 19 / FAIL 0 / WARN 0** |
| 11 | Swagger | `cms-admin` 39 路径、`site-api` 15 路径，含公司展示分组 |
| 12 | 验证码 | 验证期间临时关闭，已恢复 `true` 并重启 |

## 8. 上线注意事项

- 生产库执行 `16-company-schema.sql` 与 `17-company-menu.sql`，**跳过 18 演示数据**。
- 菜单执行后让运营账号重新登录。
- 图片仍存本地 `uploadPath`，接入 OSS 后自动走新链路；建议上传 800×600 以上图片。
- 若公司名称/简介需要更长的富文本，可后续在 `cms_page` 增加 `slug=company` 单页并在此页顶部嵌入。
