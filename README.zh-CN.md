# ktjs-vaadin

<p align="center"><img src="docs/src/jsMain/resources/static/img/ktjs-vaadin-logo.svg" width="120" alt="ktjs-vaadin"></p>

免费版 [Vaadin Web Components](https://github.com/vaadin/web-components) 的 Kotlin/JS wrapper。

[English](README.md) | [简体中文](README.zh-CN.md)

**[使用文档](https://shijianjs.github.io/ktjs-vaadin/)** ·
**[在线演示](https://shijianjs.github.io/ktjs-vaadin/demo/)** ·
**[API 文档](https://shijianjs.github.io/ktjs-vaadin/api/)**

所有免费的 `@vaadin/*` 包同步发版、共享同一个上游版本，因此合并为单个
`ktjs-vaadin-web-components` 模块：65 个 npm 包、92 个自定义元素。每个 npm 包保留独立的 Kotlin 包，
上游 mixin 建模为 `external interface`，组件可以按它真正具备的能力使用。终端应用打包时本来就会摇树，
未使用的声明不会进入最终产物；只发布一个模块也能减少 Maven Central 的 deployment 次数与版本噪音。
收费组件（Board、Charts、CRUD、Dashboard、Grid Pro、Map、Rich Text Editor）、React 绑定以及
`vaadin` / `vaadin-core` 元包不在范围内。

## 模块

| 模块 | npm 包 | wrapper 版本 | Maven Central |
| --- | --- | --- | --- |
| [ktjs-vaadin-web-components](ktjs-vaadin-web-components/README.zh-CN.md) | 65 个免费 `@vaadin/*` 包 | `25.4.1-kt.11` | [![Maven Central](https://img.shields.io/maven-central/v/io.github.shijianjs/ktjs-vaadin-web-components?label=Maven%20Central&logo=apachemaven&logoColor=white)](https://central.sonatype.com/artifact/io.github.shijianjs/ktjs-vaadin-web-components) |

## 版本约定

每个模块的版本为 `{上游 npm 版本}-kt.{修订号}`。上游 npm 版本只在根 [`package.json`](package.json)
中声明；每个模块的修订号在 [`wrapper-revisions.properties`](wrapper-revisions.properties) 中维护。
Gradle 从这两份文件推导基础版本和 `npm(...)` 依赖：

- 只发布带 `-kt.N` 后缀的版本，不存在不带后缀的版本。
- 工作树里的版本一律再带 `-SNAPSHOT`：推导出的是「下一个要发的版本」，Central 上还没有，开发构建不冒用它。
  发布时才用 `-Pktjs.release=true` 去掉后缀。
- 上游升级：改 `package.json` 里的版本，基础版本自动跟随，修订号保持不变。
- 仅 wrapper 修复：只把对应模块的修订号加一（`kt.2`、`kt.3`……）。
- 修订号按模块维护，只增不减，永不重置为 `kt.1`。发布时只发修订号变化的模块。

## 环境要求

- JDK 17 或更高（构建使用 Gradle 9.4.1）。
- Node.js 由 Kotlin Gradle 插件自动下载；`gradle.properties` 关闭了 Yarn，统一用 npm。
- 首次跑浏览器测试时由 Playwright 下载 Chromium。
- demo 的端到端测试运行在 JVM 上，使用 Playwright 的 JUnit 5 集成，不需要 `PATH` 上有 Node.js。

## 构建与测试

```bash
./gradlew build

# 单个模块的测试
./gradlew :ktjs-vaadin-web-components:jsBrowserTest

# demo 打包页面的端到端测试（JVM 上的 Playwright + JUnit 5）
./gradlew :demo:e2eTest

# GitHub Pages 站点（根目录是文档，demo 在 /demo/，API 文档在 /api/）
./gradlew pagesSite
```

新增或升级模块的 npm 依赖后，刷新共享锁文件：

```bash
./gradlew kotlinUpgradePackageLock
```

## 安装

发布到 Maven Central，group 为 `io.github.shijianjs`。把版本换成需要的那一个
（`{上游版本}-kt.{修订号}`）：

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-vaadin-web-components:25.4.1-kt.11")
}
```

POM 的 `url` 与 `scm.url` 指向本仓库，每个模块都是 Kotlin Multiplatform 项目并发布
`kotlin-tooling-metadata.json`。这是 [klibs.io](https://klibs.io/) 自动收录的条件。

## 发布

发布配置统一在根 [`build.gradle.kts`](build.gradle.kts) 中。发布由
`.github/workflows/release.yml` 执行：签名构件、为每个 Maven 坐标打一个归档，并注册到共享的
Maven Central hub；hub 之后把待发布坐标合并成一次 Central deployment。一次性配置见
[AGENTS.md](AGENTS.md) 的发布章节。

## 许可证

以 [MIT License](LICENSE) 发布。
