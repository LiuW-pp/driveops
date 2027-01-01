# Changelog

All notable changes to this project will be documented in this file.

## [0.1.0] - 2027-01-01

### Added

- 实现基于 JVM 内存的活动领域模型 `Activity` 及结果枚举 `RegistrationResult`、`CancellationResult`。
- 实现活动报名与取消功能，使用 `LinkedHashSet` 维护有效报名名单。
- 实现重复报名防护（先判重后判满）、活动容量校验与重复取消防护。
- 实现剩余名额实时计算与只读报名名单快照查询。
- 增加非法参数校验（活动 ID、标题、容量及用户 ID 非空与去首尾空格归一化）。
- 增加控制台业务演示入口 `DriveOpsConsoleDemo`。
- 增加 9 个 JUnit 5 单元测试，覆盖容量上限、重试、取消、重报、补报、归一化、异常校验与只读集合保护。
