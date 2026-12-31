---
sidebar_position: 1
title: 构建与测试
---

# 构建与测试

这一页面向修改 `ktjs-vaadin` 仓库本身的人。只使用这个封装包的读者不需要了解这里的构建流程。

## 环境要求

- JDK 21 或更新；Gradle wrapper 已提交（9.4.1）。
- Node 与 npm 由 Kotlin Gradle 插件自动下载，`kotlin.js.yarn=false` 保持 npm 为包管理器。
- 第一次跑浏览器测试时由 Playwright 下载 Chromium。
- 只有运行 `scripts/generate-theme-variants.py` 时需要 Python 3。

## 构建与测试

```bash
./gradlew build                     # 编译、Detekt、浏览器测试
./gradlew :ktjs-vaadin-web-components:jsBrowserTest
./gradlew :demo:e2eTest             # 针对打包后演示页的 Playwright 套件
./gradlew :docs:docusaurusBuild     # 文档站
./gradlew pagesSite                 # 文档在 /，demo 在 /demo/，Dokka 在 /api/
node scripts/generate-custom-properties.mjs --check
```

`build` 不跑演示页的端到端套件，也不组装 Pages 站点：两者都需要浏览器，在 CI 里是独立步骤。

## 开发

```bash
./gradlew :docs:docusaurusStart          # 本站的开发服务器
./gradlew :demo:jsBrowserDevelopmentRun  # 演示页的开发服务器
```

Docusaurus 监视站点目录，改 Markdown 会自动刷新；改 Kotlin 要先跑
`./gradlew :docs:docusaurusSite`，因为站点 import 的是编译产物。

## 生成器

wrapper 声明由已安装的 `@vaadin/*` 包里自带的 `custom-elements.json` 生成。先装好 npm 包，再重新生成：

```bash
./gradlew kotlinNpmInstall
node scripts/generate-wrappers.mjs                # wrapper、mixin、联合类型、字面量、tag 名
node scripts/generate-custom-properties.mjs       # 类型化 --vaadin-* 自定义属性（--check 只校验）
python scripts/generate-theme-variants.py         # 主题变体常量（--check 只校验）
```

`generate-theme-variants.py` 从本地的 Vaadin Flow 仓库读取 Java API（默认
`S:/workspace/github/vaadin/flow-components`），可以用 `--upstream <path>` 指向别处。
手写文件和手写包都在脚本的保留名单里，重跑时不会被覆盖。

## 目录结构

| 路径 | 内容 |
| --- | --- |
| `package.json` | npm 版本的唯一来源（Dependabot 维护） |
| `wrapper-revisions.properties` | 每个模块的 `-kt.N` 修订号 |
| `ktjs-vaadin-web-components/src/jsMain/kotlin` | 生成与手写的 wrapper 声明 |
| `ktjs-vaadin-web-components/src/jsTest/kotlin` | 对应的浏览器测试 |
| `scripts/` | wrapper、自定义属性与主题变体的生成脚本 |
| `demo/src/jsMain` | 演示页与它的 Kotlin 入口 |
| `docs/src/jsMain/kotlin` | 站点配置与侧边栏 |
| `docs/src/jsMain/resources` | Markdown 页面、MDX 首页、样式、译文 |

## 锁文件

整个 workspace 的 npm 依赖只解析一次，钉在 `kotlin-js-store/package-lock.json`。新增或升级 npm 依赖、
或者改了模块版本之后要重新生成：

```bash
./gradlew kotlinUpgradePackageLock
```

CI 会校验提交的锁文件，忘了重新生成会直接构建失败，而不是悄悄漂移。

## 更多开发文档

- 仓库根目录的 `AGENTS.md` 记录生成器约定、建模规则与发布流程。
