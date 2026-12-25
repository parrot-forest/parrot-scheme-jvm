<p align="center">
  <img src="assets/logo.jpg" alt="parrot-scheme-jvm Logo" width="220" />
</p>

<h1 align="center">parrot-scheme-jvm</h1>

<p align="center">
  <strong>面向 JVM 的 R6RS Scheme 虚拟机、分层字节码安全沙箱与百万级 Actor 运行时</strong>
</p>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.parrot-forest/parrot-scheme-jvm"><img src="https://img.shields.io/maven-central/v/io.github.parrot-forest/parrot-scheme-jvm?label=Maven%20Central&color=blue" alt="Maven Central" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-green.svg" alt="License: Apache-2.0" /></a>
  <img src="https://img.shields.io/badge/Java-11%20%7C%2017%20%7C%2021-orange.svg" alt="Java 11 | 17 | 21" />
  <a href="CHANGELOG.md"><img src="https://img.shields.io/badge/Version-0.3.1-informational.svg" alt="Version 0.3.1" /></a>
</p>

<p align="center">
  <a href="README.md">English</a> | <strong>简体中文</strong>
</p>

---

## 简介

**parrot-scheme-jvm** 是运行在 JVM 上的独立 R6RS Scheme 语言实现，集成了字节码编译器/虚拟机、可配置的分层安全沙箱（`EngineSecurityPolicy` + 指令级 `BytecodeVerifier`）、Share-Nothing 双向 Actor 运行时以及零 Java 代码启动的 Actor 引导壳。它既是可独立嵌入 Java 应用的脚本与配置引擎，也是 [Merak](https://github.com/parrot-forest/merak) 与 [Parrot](https://github.com/parrot-forest/parrot) 生态的语言底座。

### 核心特性

- **完整 R6RS 语言核心**：支持词法闭包、尾调用优化（TCO）、多次调用续延（`call/cc`）、`dynamic-wind`、卫生宏（`syntax-rules` / `syntax-case`）、完整 R6RS 数值塔（任意精度整数、有理数、高精度复数）、多值返回、库模块系统、记录、异常条件与端口 I/O。
- **分层安全模式与编译期字节码校验**：通过 `EngineSecurityPolicy` 灵活配置 **L0**（纯 `+datum` 数据解析）、**L1**（纯计算受限配置）、**L2**（远程可传输代码 + 指令白名单 `BytecodeVerifier` + 步数/内存配额）与 **L3**（完整宿主权限），天然支撑同像性配置 DSL 与安全远程求值。
- **Share-Nothing 双向 Actor 运行时**：每个 Scheme Actor 拥有完全隔离的独立 VM 与状态，Java 与 Scheme Actor 可双向收发消息；结合 JDK 21 虚拟线程已实测支撑 **1,000,000 级并发 Scheme Actor**（详见[性能报告](docs/PERFORMANCE-REPORT-T04-SCHEME-ACTOR-SCALE.md)）。
- **零 Java 启动引导壳（`actor-launcher`）**：内置 `bin/parrot-scheme-actor`，允许开发者使用纯 Scheme 脚本启动 Actor 系统、派生 Scheme/Java Actor 并执行消息编排。
- **交互式 CLI 与调试器**：内置 `bin/parrot-scheme` 命令行工具与 REPL，支持断点、单步执行与栈帧检查。

---

## 模块矩阵

| 模块 | Maven 坐标 (`io.github.parrot-forest:*`) | 说明 |
|---|---|---|
| `core` | `parrot-scheme-jvm:0.3.1` | R6RS Reader、宏展开器、字节码编译器/VM、`EngineSecurityPolicy` 与 `BytecodeVerifier` |
| `akka-api` | `parrot-scheme-jvm-akka-api:0.3.1` | 中立 Actor 消息契约与行为抽象 API |
| `akka-runtime` | `parrot-scheme-jvm-akka-runtime:0.3.1` | Share-Nothing Scheme Actor 运行时与双向派发实现 |
| `actor-launcher` | `parrot-scheme-jvm-actor-launcher:0.3.1` | 通用 Actor 系统引导壳（支持纯 Scheme 启动与配置） |
| `cli` | `parrot-scheme-jvm-cli:0.3.1` | 可执行 Fat JAR、命令行脚本入口与交互式 REPL |

---

## 快速开始

### 环境要求

- 最低 **JDK 11+**；高并发 Actor 场景推荐 **JDK 21**（支持虚拟线程）。

### 引入 Maven 依赖

```xml
<dependency>
  <groupId>io.github.parrot-forest</groupId>
  <artifactId>parrot-scheme-jvm</artifactId>
  <version>0.3.1</version>
</dependency>
```

需要 Actor 运行时或零 Java 引导壳时，按需增加 `parrot-scheme-jvm-akka-runtime` 或 `parrot-scheme-jvm-actor-launcher`。

### 嵌入 Java 代码

```java
import parrot.lang.scheme.Engine;

try (Engine engine = new Engine(System.out::print)) {
    Engine.Result result = engine.evaluate("demo.ss", "(import (rnrs)) (+ 40 2)");
    System.out.println(Engine.write(result.value)); // 42
}
```

### 使用 CLI 与 Actor 引导壳

```sh
# 从源码构建并安装到本地 Maven 仓库
mvn install

# 运行 Scheme 脚本
bin/parrot-scheme examples/tail-sum-display.ss

# 启动交互式 REPL
bin/parrot-scheme --repl

# 纯 Scheme 启动 Actor 系统（详见 docs/actor-guide/）
bin/parrot-scheme-actor examples/actor/pure-scheme-app.ss
```

---

## 文档与示例

- **文档总览**：[文档中心](docs/README.md)
- **语言手册**：[R6RS 中文参考手册](docs/R6RS-LANGUAGE-REFERENCE.md) · [标准过程声明索引](docs/reference/R6RS-DECLARATIONS.md) · [Java SDK 嵌入约定](docs/JAVA-SDK.md)
- **Actor 双向集成教程**：[Scheme × Actor 实战指南](docs/actor-guide/README.md) · [安全沙箱与 `+datum` 协议教程](docs/actor-guide/08-security-datum-and-config-dsl.md)
- **架构设计与性能**：[Engine 分层安全与数据协议设计](docs/ENGINE-SECURITY-AND-DATA-PROTOCOL.md) · [Actor 双向集成架构设计](docs/AKKA-BIDIRECTIONAL-INTEGRATION-DESIGN.md) · [百万级 Scheme Actor 性能报告](docs/PERFORMANCE-REPORT-T04-SCHEME-ACTOR-SCALE.md)
- **可运行示例**：[分级语言示例](examples/README.md) · [Actor 双向集成示例](examples/actor/README.md) · [安全沙箱示例](examples/security/README.md)

---

## 构建与验证

```sh
# 完整编译与测试
mvn test

# 构建离线二进制 SDK 包（产出 target/parrot-scheme-jvm-sdk.zip）
mvn install
python3 tools/package_sdk.py target/parrot-scheme-jvm-sdk.zip
```

更多 R6RS 公开测试集、Chez Scheme 差分验证与离线构建说明见 [docs/VERIFICATION.md](docs/VERIFICATION.md) 与 [docs/OFFLINE-BUILD.md](docs/OFFLINE-BUILD.md)。

---

## Parrot Forest 生态

| 项目 | 定位 |
|---|---|
| **[parrot](https://github.com/parrot-forest/parrot)** | 多引擎 Rust Actor 框架与 Wire 1.0 多语言联邦运行时 |
| **[merak](https://github.com/parrot-forest/merak)** | 进程内与集群化的 Java 任务图、持久工作流与 AI Agent 运行时 |
| **[merak-fsm](https://github.com/parrot-forest/merak-fsm)** | 确定性 Java 17 有限状态机库（含 Spring / Scheme / Parrot 适配） |
| **[parrot-scheme-jvm](https://github.com/parrot-forest/parrot-scheme-jvm)** | 面向 JVM 的 R6RS Scheme 解释器、分层字节码沙箱与百万级 Actor 运行时 *（本仓库）* |
| **[parrot-scheme-rust](https://github.com/parrot-forest/parrot-scheme-rust)** | 面向嵌入式的 `no_std + alloc` Rust R6RS Scheme 字节码虚拟机 |

---

## 更新日志与许可证

- **更新日志**：各版本修复细节与历史验证记录见 [CHANGELOG.md](CHANGELOG.md)。
- **许可证**：基于 [Apache License 2.0](LICENSE) 开源。
