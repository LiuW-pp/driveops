# DriveOps

面向汽车体验门店的运营管理模拟系统，采用渐进式迭代方式实现活动报名、库存管理、门店调拨与 AI 辅助运营等业务能力。

> **开发状态**：本项目持续开发中。当前版本为 **`v0.1.0`**，仅包含基于 JVM 内存的活动报名与名额管理；后文规划中的技术与功能尚未实现。

## 1. 项目背景

DriveOps 模拟虚构汽车经销商「启行汽车」的多门店运营场景。典型示例为南山店筹办 30 人咖啡拉花体验课，涉及活动名额控制、后续的礼品物料缺口检查、松山湖店跨店调拨以及 AI 辅助拟定运营草稿等需求。

本项目灵感源自汽车体验门店运营实践，属于模拟项目。所有品牌名称、门店、人员与业务数据均为虚构或合成数据，不包含任何真实企业内部资料、源代码、品牌标识或客户个人信息。

## 2. 当前版本

**`v0.1.0`** — 活动报名与名额管理

## 3. 已实现功能

以下功能均对应当前版本实际代码与测试：

- 活动基础信息建模（活动 ID、标题、容量）
- 活动容量校验（容量必须大于 0）
- 用户报名与取消报名
- 重复报名防护（含满员状态下的已报名重试）
- 重复取消与未报名取消防护
- 取消后重新报名与第三人补报支持
- 用户 ID 去首尾空格归一化处理
- 有效报名人数与剩余名额实时计算
- 报名名单只读快照查询
- 非法参数校验（抛 `IllegalArgumentException`）
- 控制台业务演示入口
- JUnit 5 单元测试

## 4. 技术栈

以下表格仅列出当前版本实际使用的技术：

| 技术 | 版本 / 说明 | 用途 |
| :--- | :--- | :--- |
| Java | 17 | 核心语言与领域模型实现 |
| Java Collections Framework | `LinkedHashSet` / `Collections.unmodifiableSet` | 维护有序、去重的有效报名名单与只读快照 |
| Maven | 3.x | 项目构建、依赖管理与测试执行 |
| JUnit 5 | `junit-jupiter` 5.12.2 | 单元测试框架 |

## 5. 核心业务规则

- 使用 `LinkedHashSet<String>` 维护有效报名名单，保留报名顺序并天然去重。
- 同一用户在同一活动中最多占用一个有效名额。
- 报名校验遵循 **先判重，再判满** 的顺序，保证已报名用户在满员时重试仍返回 `ALREADY_REGISTERED`。
- 重复取消或取消未报名用户直接返回 `NOT_REGISTERED`，不会重复释放名额。
- 剩余名额通过 `活动容量 - 有效报名人数` 实时计算。
- 对外查询报名名单返回只读副本快照（`Collections.unmodifiableSet(new LinkedHashSet<>(...))`），防止外部修改内部集合或受后续变更影响。
- 核心不变式：**有效报名人数 + 剩余名额 = 活动容量**。

```mermaid
flowchart TD
    A["调用 register(userId)"] --> B{"userId 非空且非空白?"}
    B -- 否 --> C["抛出 IllegalArgumentException"]
    B -- 是 --> D["trim() 归一化"]
    D --> E{"是否已在报名集合中?"}
    E -- 是 --> F["返回 ALREADY_REGISTERED"]
    E -- 否 --> G{"当前人数 >= 容量?"}
    G -- 是 --> H["返回 FULL"]
    G -- 否 --> I["加入 LinkedHashSet"]
    I --> J["返回 REGISTERED"]
```

## 6. 项目结构

```text
driveops/
├── pom.xml                                                 # Maven 构建配置（v0.1.0，Java 17）
├── README.md                                               # 项目说明文档
├── CHANGELOG.md                                            # 版本变更记录
├── .gitignore                                              # Git 忽略规则
└── src/
    ├── main/java/com/driveops/
    │   ├── DriveOpsConsoleDemo.java                        # 控制台业务演示入口
    │   └── activity/
    │       ├── Activity.java                               # 活动领域类（报名/取消/查询/校验）
    │       ├── RegistrationResult.java                     # 报名结果枚举
    │       └── CancellationResult.java                     # 取消结果枚举
    └── test/java/com/driveops/
        └── activity/
            └── ActivityTest.java                           # JUnit 5 单元测试（9 个用例）
```

## 7. 快速开始

### 环境要求

- JDK 17（支持 Java 17 编译与运行）
- Maven 3.8+
- Git

### 克隆、构建与运行

```bash
git clone https://github.com/LiuW-pp/driveops.git
cd driveops

# 清理、编译、测试并打包
mvn clean verify

# 运行控制台演示（Windows PowerShell 如遇中文编码可加 -Dfile.encoding=UTF-8）
java -Dfile.encoding=UTF-8 -cp target/classes com.driveops.DriveOpsConsoleDemo
```

仅运行单元测试：

```bash
mvn test
```

## 8. 运行示例

执行控制台演示后的实际输出如下：

```text
register(A) -> REGISTERED | count=1, remaining=1
register(A) -> ALREADY_REGISTERED | count=1, remaining=1
register(B) -> REGISTERED | count=2, remaining=0
register(C) -> FULL | count=2, remaining=0
南山拉花课 register(U01) -> REGISTERED | count=1, remaining=29
南山拉花课 register(U30) -> REGISTERED | count=30, remaining=0
南山拉花课 register(U31) -> FULL | count=30, remaining=0
```

## 9. 测试说明

当前版本共包含 **9 个 JUnit 5 单元测试**，覆盖以下场景：

1. 容量为 2 时依次报名 `A`、`A`、`B`、`C`，结果分别为 `REGISTERED`、`ALREADY_REGISTERED`、`REGISTERED`、`FULL`
2. 南山店 30 人活动：30 人报名成功，第 31 人被拒
3. 满员后已报名用户重试仍返回 `ALREADY_REGISTERED`
4. 同一用户取消两次仅释放一次名额，未报名用户取消不改变名额
5. 用户取消后可重新报名并再次占用名额
6. 活动满员后取消报名，第三人可补报且不影响其他用户
7. 用户 ID 自动去除首尾空格后判重
8. 非法活动参数及空/空白用户 ID 抛出 `IllegalArgumentException`
9. 返回的报名名单为只读快照，外部修改不影响内部状态

实际验证结果（`mvn -o clean verify`）：

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 10. 当前限制

- 当前采用 JVM 内存存储，程序重启后数据丢失
- 仅面向单线程执行，尚未实现并发报名控制
- 尚未提供 HTTP API
- 尚未引入数据库、缓存及身份认证

## 11. 版本演进规划

以下为项目路线规划（除 `v0.1.0` 外均为待开发内容）：

- **`v0.1.0`（已完成）**：内存活动报名及名额管理
- **`v0.2.0`（下一阶段）**：MySQL + JDBC 数据持久化
- **`v0.3.0`**：Spring Boot REST API、三层架构与 MyBatis-Plus
- **`v0.4.0`**：Spring Security 角色认证与门店数据隔离
- **`v0.5.0`**：物料库存、活动清单与缺口预检查
- **`v0.6.0`**：InnoDB 行锁、事务与并发报名防超卖
- **`v0.7.0`**：库存预留、签到去重与结算对账
- **`v0.8.0`**：跨门店调拨状态机与守恒校验
- **`v1.0.0`**：Redis Cache Aside 缓存、查询优化、Docker Compose 与 CI
- **`v1.1.0`**：基于 Spring AI 的规范问答 RAG 与来源引用
- **`v2.0.0`**：业务 Agent、工具调用与人工确认机制
- **`v3.0.0`（选修）**：试驾车辆时间区间调度与资源锁
