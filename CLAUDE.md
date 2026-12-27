# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**ph-commons** is a multi-module Java 17+ utility library (`com.helger.*`) with 35 Maven modules. Core modules: `ph-base` → `ph-collection` → `ph-commons` (in dependency order). Testing uses JUnit 4.

The library version is available at runtime via `com.helger.base.CCommonsVersion.BUILD_VERSION` (and `BUILD_TIMESTAMP`), read via `com.helger.base.version.BuildVersionInfo.readFromClassPath` from `ph-base/src/main/resources/ph-commons-version.properties`. `BuildVersionInfo` is the shared loader for the `C*Version` classes of the other phax libraries. That file is filtered by Maven (`${project.version}`, `${maven.build.timestamp}`), so `ph-base/pom.xml` filters `*.properties` resources only - do not add other `.properties` files to `ph-base` resources containing `${...}` that must stay literal.

Property based tests use the in-house engine in `ph-unittest-property` (`PropertyChecker`, `Generators`), called from plain JUnit 4 `@Test` methods. It depends only on `ph-annotations`, so even `ph-base` can use it as a test dependency (`ph-unittest-support` cannot, as it depends on `ph-base`). The system properties `ph.property.tries` (default 200, overridden by `setTries` in code), `ph.property.tries.factor` (multiplies the tries of all properties, including those set in code - e.g. for nightly runs) and `ph.property.seed` (to reproduce a failure) apply to all properties.

## Build Commands

```bash
# Install all modules (required before testing individual modules)
mvn install -DskipTests

# Full build with tests (~2 minutes)
mvn install

# Test a specific module
mvn test -pl ph-base

# Run a single test class
mvn test -pl ph-base -Dtest=ValueEnforcerTest

# Validation
mvn spotbugs:check
mvn forbiddenapis:check
```

**Critical**: Always run `mvn install -DskipTests` before testing individual modules due to inter-module dependencies.

## CI

GitHub Actions matrix: Java 17, 21, 25. Command: `mvn --batch-mode --update-snapshots install`.

## Coding Conventions

### Naming (Hungarian Notation)

- **Interfaces**: `I` prefix (`ICommonsList`, `IBuilder<T>`)
- **Instance fields**: `m_` prefix with type hint (`m_aItems`, `m_nSize`, `m_bEnabled`, `m_sName`)
- **Static fields**: `s_` prefix (`s_aLogger`); static final may use UPPER_CASE
- **Type prefixes**: `a` (object/array), `b` (boolean), `c` (char), `d` (double), `e` (enum), `f` (float), `n` (numeric), `s` (String)
- **Private methods**: underscore prefix (`_doSomething()`)
- **Abstract classes**: `Abstract` prefix; **Helper classes**: `Helper` suffix; **Test classes**: `Test` suffix

### Formatting

- 2-space indentation, no tabs
- K&R brace style (opening brace on same line)

### Class Structure Order

1. Static fields → 2. Instance fields → 3. Constructors → 4. Private methods → 5. Protected/package methods → 6. Public instance methods → 7. Public static methods

### Helper/Utility Classes

Must be `final` with private constructor and a `@PresentForCodeCoverage` dummy instance:
```java
@Immutable
public final class FooHelper {
  @PresentForCodeCoverage
  private static final FooHelper INSTANCE = new FooHelper();
  private FooHelper() {}
}
```

### Annotations

- **Nullness**: `@NonNull` / `@Nullable` (from `org.jspecify`). Never annotate primitives with `@Nullable` — use wrapper types instead. Arrays of primitives can be `@Nullable`.
- **Return types**: `@ReturnsMutableCopy` / `@ReturnsImmutableObject`
- **Thread safety**: `@ThreadSafe` / `@NotThreadSafe` / `@Immutable` on every class (runtime retention since 12.9.5). SPI interfaces may declare `@IsSPIInterface (threadSafety = ESPIThreadSafety.REQUIRED / NOT_REQUIRED)` (default `UNSPECIFIED`); `SPITestHelper` warns about implementations of a `REQUIRED` interface without `@ThreadSafe` / `@Immutable`
- **Constraints**: `@Nonnegative` (>= 0; use `@Nonnegative (zeroAllowed = false)` for values that must be > 0, e.g. when `ValueEnforcer.isGT0` is used), `@Nonempty`

### Key Patterns

- **Parameter validation**: Always use `ValueEnforcer` (`ValueEnforcer.notNull()`, `.notEmpty()`, `.isGT0()`)
- **Thread-safe classes**: Use `SimpleReadWriteLock` with `AutoLock` in try-with-resources
- **Builders**: Implement `IBuilder<T>` or `IResettableBuilder<T>` with fluent API
- **Collections**: Use `CommonsArrayList`, `CommonsHashMap`, etc. (not raw JDK collections)
- **Logging**: `private static final Logger LOGGER = LoggerFactory.getLogger(ClassName.class);`
- **Three-state logic**: `ETriState` instead of `Boolean`
- **No `serialVersionUID`** — handled by Java runtime
- **XML resolvers are secure by default** (`ph-xml`): `SimpleLSResourceResolver`, `DefaultEntityResolver` and `DefaultTransformURIResolver` block remote URL schemes unless `setAllowedRemoteSchemes` allows them, and `SimpleLSResourceResolver` answers external DTD requests (type `XMLConstants.XML_DTD_NS_URI`, e.g. a `DOCTYPE` in an XML Schema) with an empty DTD unless `setLoadExternalDtds (true)` (since 12.9.1). The checks are in the `final` `mainResolveResource`, so subclasses overriding `internalResolveResource` cannot bypass them
- **HTTP header values** (`ph-http`): `Rfc9110HeaderValueParser` is the shared parser for comma separated lists, `;` parameters and quoted strings (lenient: invalid parameters are skipped with a warning). The `Accept*` handlers use it; `HttpForwardedHeaderParser` only uses its list splitting and quoted-string character checks, because RFC 7239 elements have no leading value and invalid hops must be rejected as a whole
- **Configuration keys** (`ph-config`): `ConfigKeyHelper` defines the key rule `[a-z][a-z0-9_-]*(\.[a-z0-9_-]+)*`, max 255 chars (same as ph-oton user settings). Since 12.9.2 `Config` lookups and keys read by the properties/JSON sources only log a warning once per key; since 12.9.4 keys that only differ in case from a valid key (e.g. `http.useDNSClientCache`) do not warn, as lookups will become case insensitive; rejection is planned for the next major version (`@ChangeNextMajorRelease ("Reject invalid configuration keys")`). Use lower case keys in new code and tests. Values are limited to `ConfigKeyHelper.VALUE_MAX_LENGTH` (4 Mi chars); too long values also only warn once per key (to be ignored in the next major version)

### File Headers

Every Java file must have the Apache License 2.0 header with copyright: `Copyright (C) YYYY-YYYY Philip Helger (www.helger.com)`

### Performance

Prefer regular iteration over Stream API. Avoid unnecessary object creation. Use primitive arrays where possible.
