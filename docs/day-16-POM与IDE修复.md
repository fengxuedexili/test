# Day 16 · POM / IDE 报错修复

> 现象：VS Code 中 `pom.xml` 出现红色报错，Java 语言服务器日志反复提示 `ruoyi does not exist`。

## 1. 根因

当前 VS Code 打开的是 `D:\VUE-WorkSpace\2027`，该目录下同时存在两套 Maven 工程：

| 工程 | groupId:artifactId:version |
|---|---|
| `RuoYi-Vue-springboot3`（旧基座） | `com.ruoyi:ruoyi:3.9.1` |
| `site`（当前官网） | `com.ruoyi:ruoyi:3.9.1`（修复前） |

两者**坐标完全相同**，Java 语言服务器用 Maven 坐标标识工程，导入后发生冲突：

```
The project cannot be built until its prerequisite ruoyi-system is built.
Java Model Exception: Error in Java Model (code 969): ruoyi does not exist
```

父工程被视为“不存在”，子模块（如 `ruoyi-cms`）的构建路径无法解析，IDE 于是在 pom 与源码上标红。命令行 `mvn` 从 `site` 目录构建时走 reactor，不受影响，所以出现「命令行能打包、IDE 报错」的现象。

另外日志中的 `NoSuchMethodError: CoreTestSearchEngine.hasJUnit6TestAnnotation` 属于 Java 扩展自身版本/缓存问题，与 pom 无关。

## 2. 修复内容

### 2.1 父工程坐标改名（8 个 pom）

将 `site` 工程的父坐标由 `com.ruoyi:ruoyi:3.9.1` 改为 `com.ruoyi:site:3.9.1`：

- `pom.xml`（根，`<artifactId>site</artifactId>`）
- `ruoyi-admin/pom.xml`
- `ruoyi-cms/pom.xml`
- `ruoyi-common/pom.xml`
- `ruoyi-framework/pom.xml`
- `ruoyi-generator/pom.xml`
- `ruoyi-quartz/pom.xml`
- `ruoyi-system/pom.xml`

子模块的 `<parent><artifactId>` 同步改为 `site`，`relativePath` 仍默认指向 `../pom.xml`。

### 2.2 安装新父 POM 到本地仓库

```powershell
cd D:\VUE-WorkSpace\2027\site
mvn -B -N install -DskipTests
```

安装后本地仓库存在 `D:\apache-maven-repository\com\ruoyi\site\3.9.1\site-3.9.1.pom`，IDE 即使单独解析子模块也能找到父工程。

### 2.3 VS Code 工作区排除旧工程

新增 `D:\VUE-WorkSpace\2027\.vscode\settings.json`（不在仓库内，按机器生效）：

```json
{
  "java.configuration.updateBuildConfiguration": "automatic",
  "java.import.exclusions": [
    "**/node_modules/**",
    "**/.metadata/**",
    "**/RuoYi-Vue-springboot3/**",
    "**/1117/**"
  ],
  "maven.excludedFolders": [
    "**/RuoYi-Vue-springboot3/**",
    "**/1117/**"
  ],
  "files.watcherExclude": {
    "**/site/site-admin/node_modules/**": true,
    "**/site/site-web/node_modules/**": true,
    "**/site/**/target/**": true,
    "**/RuoYi-Vue-springboot3/**": true
  }
}
```

### 2.4 IDE 侧操作（需要手动一次）

1. `Ctrl+Shift+P` → **Developer: Reload Window**
2. 如仍标红：`Ctrl+Shift+P` → **Java: Clean Java Language Server Workspace** → 选择 Restart and delete
3. 仍出现 JUnit `NoSuchMethodError`：升级 “Extension Pack for Java” / “Language Support for Java”，或清理后重载窗口

> 更彻底的方式：直接用 VS Code 打开 `D:\VUE-WorkSpace\2027\site`（单工程），不再与旧基座同窗口。

## 3. 验证记录（2026-11-30）

| # | 检查项 | 结果 |
|---|---|---|
| 1 | 全库检索旧父坐标 | 8 处，已全部改为 `site` |
| 2 | 其它引用（代码/脚本/文档） | 无 |
| 3 | `mvn -B validate` | BUILD SUCCESS（8 模块） |
| 4 | `mvn -B -q -DskipTests compile` | 退出码 0 |
| 5 | `mvn -B -N install` | 安装 `com.ruoyi:site:3.9.1` 成功 |
| 6 | 新父 POM 内容 | 含 `springdoc 2.8.16`，无 knife4j 残留 |
| 7 | 业务代码/接口 | 无变更，运行中的后端不受影响 |

## 4. 注意事项

- 命令行构建命令不变：`mvn clean package`、`mvn -pl ruoyi-cms -am ...`。
- 不要再把 `RuoYi-Vue-springboot3` 与 `site` 同时导入同一个 VS Code/IDEA 窗口（坐标冲突会重现）。
- `com.ruoyi:ruoyi:3.9.1` 仍保留在本地仓库供旧工程使用，互不影响。
- 若团队使用 IDEA：关闭旧工程窗口，或在 Maven 面板中 Remove 旧工程后 Reimport。
