# Changelog

## 0.3.1

- Added direct `Printer.write(Value, boolean, Appendable)` output without constructing a complete result string.
- Reduced single-datum reader overhead by counting parsed datums without materializing an intermediate list.
- Preserved the existing `Printer.render`, Reader diagnostics, resource budgets, and datum output grammar.

All notable changes to **parrot-scheme-jvm** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [0.3.0] - 2026-12-16

### Added
- **Maven Central Release (`io.github.parrot-forest`)**: Published `parrot-scheme-jvm`, `parrot-scheme-jvm-akka-api`, `parrot-scheme-jvm-akka-runtime`, `parrot-scheme-jvm-actor-launcher`, and `parrot-scheme-jvm-cli` (`0.3.0`) under Apache-2.0.
- **Tiered Engine Security & Bytecode Verification**:
  - Configurable `EngineSecurityPolicy` (L0 pure datum parsing, L1 restricted pure computation, L2 sandboxed bytecode-whitelisted execution, L3 full host access) backed by compile-time `BytecodeVerifier`.
  - Canonical `+datum` S-expression data exchange protocol for safe cross-service configuration and remote evaluation.
- **Bidirectional Actor Runtime & Zero-Java Launcher**:
  - Share-nothing Scheme Actor runtime (`akka-api`, `akka-runtime`) supporting JDK 21 virtual-thread execution scaled to 1,000,000 concurrent Scheme Actors (see [docs/PERFORMANCE-REPORT-T04-SCHEME-ACTOR-SCALE.md](docs/PERFORMANCE-REPORT-T04-SCHEME-ACTOR-SCALE.md)).
  - Neutral bootstrap launcher (`actor-launcher`, `bin/parrot-scheme-actor`) allowing pure Scheme scripts to start actor systems, spawn Scheme/Java actors, and exchange messages bidirectionally.
- **Comprehensive Documentation**:
  - Integrated actor bidirectional guide (`docs/actor-guide/`), security/protocol design (`docs/ENGINE-SECURITY-AND-DATA-PROTOCOL.md`), and runnable examples (`examples/actor/`, `examples/security/`).

## [0.2.8]

### Fixed
- Improved complex `expt` scaling when the base is close to `1` and the exact or floating-point exponent exceeds double precision range (e.g., `(expt (+ 1.0 (* 0+1i (expt 2 -1050))) (expt 2 1050))` now returns `0.5403023058681398+0.8414709848078965i` instead of `NaN`).

## [0.2.7]

### Fixed
- Fixed premature underflow in complex change-of-base `log` near `1` (e.g., `(log z z)` for `z = 1 + 10^-400i` returns `1.0+0.0i`).

## [0.2.4]

### Fixed
- (`0.2.4-rc.4`) Supported large precision arguments in `number->string` / `string->number` (e.g., `(number->string 1.5 10 1048576)` and `#e1.25|2147483648`).
- (`0.2.4-rc.3`) Fixed long-list traversal in `memq`, `memv`, `member`, and association-list lookup procedures past 1,048,577 pairs.
- (`0.2.4-rc.2`) Supported arbitrary-precision indices beyond 64-bit integers on cyclic lists in `list-ref` and `list-tail`.
- (`0.2.4-rc.1`) Fixed wide hash keys (262,144-byte bytevectors and 262,144-element vectors) under `equal-hash` / `equal?`.

## [0.2.3]

### Verified
- Passed 923 public R6RS programs (835 strictly identical to frozen Chez baseline, 88 documented differences) and 25/25 portable third-party suite entrypoints.
