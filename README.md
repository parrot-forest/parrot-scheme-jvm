<p align="center">
  <img src="assets/logo.jpg" alt="parrot-scheme-jvm Logo" width="220" />
</p>

<h1 align="center">parrot-scheme-jvm</h1>

<p align="center">
  <strong>R6RS Scheme VM for the JVM with Tiered Bytecode Sandboxing & 1M+ Share-Nothing Actor Runtime</strong>
</p>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.parrot-forest/parrot-scheme-jvm"><img src="https://img.shields.io/maven-central/v/io.github.parrot-forest/parrot-scheme-jvm?label=Maven%20Central&color=blue" alt="Maven Central" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-green.svg" alt="License: Apache-2.0" /></a>
  <img src="https://img.shields.io/badge/Java-11%20%7C%2017%20%7C%2021-orange.svg" alt="Java 11 | 17 | 21" />
  <a href="CHANGELOG.md"><img src="https://img.shields.io/badge/Version-0.3.1-informational.svg" alt="Version 0.3.1" /></a>
</p>

<p align="center">
  <strong>English</strong> | <a href="README_CN.md">简体中文</a>
</p>

---

## Overview

**parrot-scheme-jvm** is a standalone R6RS Scheme implementation for the JVM combining a bytecode compiler/VM, a configurable tiered security sandbox (`EngineSecurityPolicy` + compile-time `BytecodeVerifier`), a share-nothing bidirectional Actor runtime, and a zero-Java bootstrap launcher. It serves both as an embeddable scripting/configuration engine for Java applications and as the language runtime powering the [Merak](https://github.com/parrot-forest/merak) and [Parrot](https://github.com/parrot-forest/parrot) ecosystem.

### Key Features

- **Comprehensive R6RS Core**: Lexical closures, proper tail calls (TCO), multi-shot continuations (`call/cc`), `dynamic-wind`, hygienic macros (`syntax-rules` / `syntax-case`), full R6RS numeric tower (arbitrary-precision integers, rationals, high-precision complex arithmetic), multiple values, libraries, records, conditions, and ports.
- **Tiered Security Sandbox & Bytecode Verification**: Configurable `EngineSecurityPolicy` levels—**L0** (pure `+datum` data parsing), **L1** (pure computation for computable configs), **L2** (transmittable remote code enforced by opcode-whitelisted `BytecodeVerifier` + step/memory quotas), and **L3** (full host access)—enabling safe homoiconic configuration DSLs and remote code evaluation.
- **Share-Nothing Bidirectional Actor Runtime**: Each Scheme Actor runs in an isolated VM with bidirectional Java↔Scheme messaging. Backed by JDK 21 virtual threads, it has been benchmarked at **1,000,000+ concurrent Scheme Actors** (see [Scale Benchmark Report](docs/PERFORMANCE-REPORT-T04-SCHEME-ACTOR-SCALE.md)).
- **Zero-Java Actor Launcher (`actor-launcher`)**: `bin/parrot-scheme-actor` lets pure Scheme programs bootstrap an Actor system, spawn Scheme or Java Actors, and orchestrate message flows without writing Java boilerplate.
- **Interactive CLI & Debugger**: Ships with `bin/parrot-scheme` for script execution, interactive REPL, breakpoints, stepping, and frame inspection.

---

## Module Matrix

| Module | Maven Coordinates (`io.github.parrot-forest:*`) | Description |
|---|---|---|
| `core` | `parrot-scheme-jvm:0.3.1` | R6RS reader, macro expander, bytecode compiler/VM, `EngineSecurityPolicy` & `BytecodeVerifier` |
| `akka-api` | `parrot-scheme-jvm-akka-api:0.3.1` | Neutral Actor messaging contract and behavior APIs |
| `akka-runtime` | `parrot-scheme-jvm-akka-runtime:0.3.1` | Share-nothing Scheme Actor runtime and bidirectional dispatcher |
| `actor-launcher` | `parrot-scheme-jvm-actor-launcher:0.3.1` | Generic Actor bootstrap shell for pure-Scheme entrypoints |
| `cli` | `parrot-scheme-jvm-cli:0.3.1` | Executable CLI fat JAR, script runner, and interactive REPL |

---

## Quick Start

### Requirements

- Minimum **JDK 11+**; **JDK 21** recommended for high-concurrency virtual-thread Actor workloads.

### Maven Dependency

```xml
<dependency>
  <groupId>io.github.parrot-forest</groupId>
  <artifactId>parrot-scheme-jvm</artifactId>
  <version>0.3.1</version>
</dependency>
```

Add `parrot-scheme-jvm-akka-runtime` or `parrot-scheme-jvm-actor-launcher` when using the Actor runtime or zero-Java bootstrap launcher.

### Embed in Java

```java
import parrot.lang.scheme.Engine;

try (Engine engine = new Engine(System.out::print)) {
    Engine.Result result = engine.evaluate("demo.ss", "(import (rnrs)) (+ 40 2)");
    System.out.println(Engine.write(result.value)); // 42
}
```

### CLI & Actor Launcher

```sh
# Build and install locally from source
mvn install

# Run a Scheme script
bin/parrot-scheme examples/tail-sum-display.ss

# Start interactive REPL
bin/parrot-scheme --repl

# Launch an Actor system from pure Scheme (see docs/actor-guide/)
bin/parrot-scheme-actor examples/actor/pure-scheme-app.ss
```

---

## Documentation & Examples

- **Documentation Hub**: [docs/README.md](docs/README.md)
- **Language Reference**: [R6RS Reference Manual](docs/R6RS-LANGUAGE-REFERENCE.md) · [Procedure Declarations Index](docs/reference/R6RS-DECLARATIONS.md) · [Java SDK Guide](docs/JAVA-SDK.md)
- **Actor & Security Guides**: [Scheme × Actor Guide](docs/actor-guide/README.md) · [Security Sandbox & `+datum` Protocol](docs/actor-guide/08-security-datum-and-config-dsl.md)
- **Architecture & Benchmarks**: [Tiered Engine Security & Data Protocol](docs/ENGINE-SECURITY-AND-DATA-PROTOCOL.md) · [Actor Bidirectional Architecture](docs/AKKA-BIDIRECTIONAL-INTEGRATION-DESIGN.md) · [1M Scheme Actor Scale Report](docs/PERFORMANCE-REPORT-T04-SCHEME-ACTOR-SCALE.md)
- **Runnable Examples**: [Graded Language Examples](examples/README.md) · [Actor Interop Examples](examples/actor/README.md) · [Security Sandbox Examples](examples/security/README.md)

---

## Building & Verification

```sh
# Run unit and integration tests
mvn test

# Package standalone binary SDK (target/parrot-scheme-jvm-sdk.zip)
mvn install
python3 tools/package_sdk.py target/parrot-scheme-jvm-sdk.zip
```

See [docs/VERIFICATION.md](docs/VERIFICATION.md) for R6RS public test suites and Chez Scheme differential checks, and [docs/OFFLINE-BUILD.md](docs/OFFLINE-BUILD.md) for air-gapped source builds.

---

## Parrot Forest Ecosystem

| Project | Description |
|---|---|
| **[parrot](https://github.com/parrot-forest/parrot)** | Multi-engine Rust Actor framework & Wire 1.0 polyglot runtime |
| **[merak](https://github.com/parrot-forest/merak)** | In-process & clustered Java task-graph, durable workflow & Agent runtime |
| **[merak-fsm](https://github.com/parrot-forest/merak-fsm)** | Deterministic Java 17 finite state machine library with Spring, Scheme & Parrot adapters |
| **[parrot-scheme-jvm](https://github.com/parrot-forest/parrot-scheme-jvm)** | R6RS Scheme VM for the JVM with tiered bytecode security & 1M+ Actor runtime *(this repo)* |
| **[parrot-scheme-rust](https://github.com/parrot-forest/parrot-scheme-rust)** | Embeddable `no_std + alloc` Rust R6RS Scheme bytecode VM with slice scheduling |

---

## Changelog & License

- **Changelog**: See [CHANGELOG.md](CHANGELOG.md) for version history and fix records.
- **License**: Licensed under the [Apache License 2.0](LICENSE).
