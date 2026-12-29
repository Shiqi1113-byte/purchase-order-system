# 采购与订单管理系统（purchase-order-system）

面向课程实训的采购下单后台：用户登录 → 账户扣款 → 生成订单 → 批量写入订单明细 → 多条件分页检索，重点做了**查询性能优化**与**写入/扣款的数据一致性**。

> 说明：这是本人大学课程实训阶段的项目（原课程工程按 `dayXX` 命名，已统一整理为本仓库的两个模块）。Java 包名保留 `com.jlu` / `com.tjm`，模块名与目录做了重命名。

## 目录结构

```
purchase-order-system/
├── order-service/          可独立启动的 Spring Boot 主服务（6 张表、12 个接口）
│   ├── src/main/java/com/jlu/
│   │   ├── controller/     AccountController / TankController / OrderController / UserController
│   │   ├── service/        AccountService(转账/扣款) OrderService(下单/分页检索) TankService / UserService
│   │   ├── mapper/         MyBatis 接口（注解 + XML 两种写法）
│   │   ├── interceptor/    JwtInterceptor（除 /login 与接口文档外，所有请求校验 Authorization）
│   │   └── config/         WebConfig、Knife4jConfig
│   └── src/main/resources/mapper/   OrderMapper.xml（动态 SQL + 嵌套查询）、OrderDetailMapper.xml（批量插入）、TankMapper.xml（LEFT JOIN 聚合）
├── equipment-module/       课程第二阶段练习片段（MyBatis 嵌套查询 + 乐观锁扣减），未提供启动类，不单独运行
├── sql/
│   ├── schema.sql          order-service 的 6 张表（由本机 MySQL 8.0 导出）
│   └── equipment_module.sql equipment-module 对应的 t_category / t_equipment（按实体字段整理，供参考）
├── bench/
│   ├── query_bench.py      可复现的查询/写入耗时对比脚本
│   └── RESULTS.md          实测结果与 EXPLAIN
└── README.md
```

## 技术栈

Java 17 · Spring Boot 3.2.3 · MyBatis 3.0.3 · MySQL 8.0 · Redis（StringRedisTemplate，列表缓存 5 分钟）· PageHelper 1.4.6 · JWT（java-jwt 4.4.0）· AOP · Knife4j（OpenAPI 3）· Maven

## 快速开始

1. 建表（6 张表）：

   ```bash
   mysql -uroot -p < sql/schema.sql
   ```

2. 配数据库账号：`application.properties` 里用环境变量读取，不要写死密码

   ```bash
   # Windows PowerShell
   $env:DB_USERNAME="root"; $env:DB_PASSWORD="你的密码"
   ```

3. 启动（需要本机已启动 MySQL 和 Redis，默认连 127.0.0.1:6379）：

   ```bash
   cd order-service
   mvn spring-boot:run
   ```

4. 接口文档：<http://localhost:8080/doc.html>（Knife4j）。除 `/login` 与文档静态资源外，请求头都要带 `Authorization: <登录返回的 token>`。

## 接口清单（order-service，12 个）

| 模块 | 方法与路径 | 说明 |
|---|---|---|
| 用户 | `POST /login` | 校验账号密码，返回 JWT |
| 账户 | `GET /fire` | 查询全部资金账户 |
| 账户 | `GET /get?id=` | 按 id 查账户 |
| 账户 | `POST /add` | 新增账户 |
| 账户 | `POST /transfer?fromId=&toId=&amount=` | 转账（`@Transactional`，余额不足抛业务异常回滚） |
| 账户 | `POST /account/buyAmmo` | 扣款示例（`@Transactional`） |
| 坦克 | `GET /tank/fireTank?pageNum=&pageSize=` | 分页列表，Redis 缓存 5 分钟，key = `tank:page:{pageNum}:{pageSize}` |
| 坦克 | `POST /tank/addTank` | 新增坦克（同型号查重） |
| 坦克 | `GET /tank/getDetails?id=` | 坦克 + 武器，`LEFT JOIN` + `<collection>` 一次折叠 |
| 坦克 | `GET /tank/testRedis` | Redis 连通性测试 |
| 订单 | `POST /order/buy` | 下单：扣余额 → 插入订单（回填自增主键）→ `<foreach>` 批量写明细（同一事务） |
| 订单 | `POST /order/search` | 多条件分页检索订单 + 明细（PageHelper） |

equipment-module 另有 `POST /weapon/create`（参数校验示例，未落库）及未挂 Controller 的 `UserService / CategoryService / EquipmentService`（乐观锁扣减 + 3 次重试）。

## 实测数据（重点项目）

数据来源：本机 MySQL 8.0.46，自建 20 万条订单 + 60 万条明细（5,000 个用户、每单 3 条明细），每项跑 5 次取中位数，脚本见 `bench/query_bench.py`。

| 场景 | 一页 20 条订单的明细聚合耗时 | 说明 |
|---|---|---|
| 无索引 + `<collection select>` 嵌套子查询（1 + 20 条 SQL） | **约 1.37 s** | 单条明细查询 67 ms；`EXPLAIN` 为 `type=ALL`，扫 599,280 行 |
| 给 `t_order_detail(order_id)` 建索引，仍是 1 + 20 条 | **约 24 ms** | 单条 0.06~0.1 ms；`EXPLAIN` 为 `ref`，只扫 3 行 |
| 单条 `LEFT JOIN` 一次查回 | 24.8 ms | 一对多会把 20 单拆成 60 行，PageHelper 的 count 与 limit 行数会失真，故未采用 |
| **两段式：先分页取主键 + `WHERE order_id IN (...)` 批量查明细（2 条 SQL）** | **22 ms** | 其中 IN 明细 0.3 ms；分页正确、SQL 条数固定 |
| 写入：20 条明细逐条 insert vs `<foreach>` 单条多值 insert | 37 ms → **2 ms** | 主键由 `useGeneratedKeys` 回填 |

## 主要设计点

- **批量写入**：`OrderDetailMapper.batchInsert` 用 `<foreach>` 拼单条多值 `INSERT`，替代循环逐条插入。
- **事务一致性**：`OrderService.buyAmmo` 把「查价并组明细 → 校验余额 → 写订单 → 批量写明细 → 更新账户」放在同一个 `@Transactional` 里，余额不足抛 `BusinessException` 整体回滚，避免「钱扣了、单没落库」。
- **乐观锁防超卖**（equipment-module）：`UPDATE t_equipment SET stock = stock - 1, version = version + 1 WHERE id = ? AND version = ? AND stock > 0`，影响行数为 0 时重查最新版本号自旋重试，最多 3 次。
- **缓存**：坦克列表分页结果缓存 5 分钟；`TankService.updateTank` 注册 `TransactionSynchronization.afterCommit()`，事务提交成功后再删缓存，避免读到旧值。
- **统一返回与异常**：`Result<T>` + `GlobalExceptionHandler`（`@RestControllerAdvice`）统一包装成功/失败响应。

## 已知不足（如实记录）

- 课程实训规模，无真实流量，所以没有压测 QPS/并发指标；上面给的是可复现的 SQL 级实测。
- 登录密码为明文比对、JWT 无刷新机制；`JwtUtil` 密钥写在代码里，不适合生产。
- 列表缓存 key（`tank:page:*`）与 `updateTank` 里删除的 key（`tank:detail:{id}`）未对齐，列表缓存目前只靠 5 分钟 TTL 过期。
- `equipment-module` 是课程第二阶段练习稿：没有启动类与 `application.properties`，`CategoryMapper` 的语句写在 `UserMapper.xml` 下、`EquipmentMapper` 的 `@Select` 表名写的是 `equipment`（XML 里是 `t_equipment`），保留原样作为练习记录。
- 无单元测试；代码注释保留了课上记录时的口语化风格。

## License

MIT
