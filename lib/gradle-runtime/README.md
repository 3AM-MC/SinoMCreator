# Gradle 9.9.3 Tooling API runtime

Unmodified jars copied from `lib/` of the official Gradle 9.9.3 binary distribution
(the same distribution the Gradle Wrapper downloads from the Huawei Cloud mirror,
`https://repo.huaweicloud.com/gradle/gradle-9.9.3-bin.zip`).

## Why these jars live here

The Tooling API jar inside a Gradle distribution (`gradle-tooling-api-9.9.3.jar`) is only the
consumer-facing part. It calls into Gradle's internal support classes (`gradle-base-services`,
`gradle-stdlib-java-extensions`, `gradle-logging`, ...) at runtime. Upstream MCreator got a
self-contained artifact from `https://repo.gradle.org/gradle/libs-releases`
(`org.gradle:gradle-tooling-api:9.8.2`). That repository is not available from the domestic
Maven mirror, and the thin distribution jar alone fails with
`java.lang.NoClassDefFoundError: org/gradle/internal/exceptions/DefaultMultiCauseException`
as soon as MCreator opens a workspace (`GradleConnector.newCancellationTokenSource()`).

The jars in `lib/api` (for example `gradle-public-api-legacy-9.9.3.jar`) are API stubs whose
methods throw `java.lang.Error`; they cannot be used at runtime either.

## What is included

All 28 runtime support jars from the distribution's `lib/` that the Tooling API consumer needs:

- `gradle-tooling-api`, `gradle-base-services`, `gradle-core-api`, `gradle-stdlib-java-extensions`
- `gradle-wrapper-shared`, `gradle-build-discovery`, `gradle-build-discovery-impl`, `gradle-build-operations`,
  `gradle-build-process-services`
- `gradle-classloaders`, `gradle-collections`, `gradle-concurrent`, `gradle-files`, `gradle-file-temp`,
  `gradle-native`, `gradle-functional`, `gradle-io`
- `gradle-logging`, `gradle-logging-api`, `gradle-enterprise-logging`, `gradle-enterprise-workers`
- `gradle-messaging`, `gradle-time`, `gradle-base-asm`
- `gradle-service-lookup`, `gradle-service-provider`, `gradle-service-registry-impl`, `gradle-service-registry-builder`

Plus two small runtime dependencies the application does not already provide:

- `asm-9.10.1.jar` (the ASM jar bundled with the distribution)
- `javax.inject-1.jar`

Third-party libraries that MCreator already ships in newer or equal versions (Guava 33.8.0-jre,
failureaccess 1.0.3, jspecify 1.0.1, jsr305 3.0.2, error_prone_annotations 2.52.0, commons-io 2.22.0,
slf4j-api 2.0.20, slf4j-nop 2.0.20) are intentionally **not** duplicated here; they come from the
Maven dependencies in `build.gradle`. Note that SLF4J will report more than one provider because
Gradle's logging module registers its own; its `StaticLoggerProvider` is the one selected, which is
harmless for the application (its own logging uses Log4j2).

## Maintenance

When the Gradle Wrapper version changes, replace these jars from the matching distribution's `lib/`
and update this file. Do not place API stubs or `lib/plugins` jars here.
