# 压测与实测结果（采购与订单管理系统）

- 环境：Windows 本机，MySQL 8.0.46，InnoDB，默认参数
- 数据：`t_order` 200,000 行（5,000 个用户、每个用户 40 单）、`t_order_detail` 600,000 行（每单 3 条）
- 表结构：与 `sql/schema.sql` 一致（`t_order_detail` 初始只有主键，没有 `order_id` 索引）
- 方法：同一连接内 `SET profiling=1` + `SHOW PROFILES`，每项跑 5 次取中位数
- 复现：`python bench/query_bench.py`（只操作 `resume_bench` 库，不动其他库；脚本顶部 `MYSQL` 路径和账号按本机改）

## 结果

| 场景 | 一次「一页 20 条订单 + 明细」耗时 | 备注 |
|---|---|---|
| A. 无索引 + `<collection select>` 嵌套子查询（1 + 20 条 SQL） | **约 1.37 s**（1379 / 1365 ms） | 单条明细 67 ms；`EXPLAIN`：`type=ALL, rows=599280, Using where` |
| B. 建 `idx_detail_order_id(order_id)` 后同样 1 + 20 条 | **约 24 ms**（23.6 / 24.0 ms） | 单条 0.06~0.1 ms；`EXPLAIN`：`type=ref, key=idx_detail_order_id, rows=3, Using index` |
| C. 单条 `LEFT JOIN` 一次查回 | 24.8 / 25.2 ms | 20 单被展开成 60 行；PageHelper 的 count 与 limit 按行算会失真 |
| D. 两段式：先分页取主键 + `WHERE order_id IN (...)` 批量查明细（2 条 SQL） | **约 22 ms**（22.4 / 22.5 ms） | 其中主查询 22.0 ms（`user_id` 无索引，20 万行全表扫 + filesort），IN 明细 0.3 ms |
| F. 写 20 条明细：逐条 insert vs 单条多值 insert | 37 / 36 ms → **2 ms**（2.4 / 1.9 ms） | 对应 `OrderDetailMapper.batchInsert` 的 `<foreach>` 写法 |

## 为什么最终选两段式（D）而不是 LEFT JOIN（C）

1. 耗时上 B / C / D 同一量级（都 ~22–25 ms），瓶颈已经落在主表 `t_order` 侧无索引的全表扫描上；
2. 一对多 `LEFT JOIN` 会把结果集行数放大（20 单 × 3 明细 = 60 行），`LIMIT 20` 只覆盖到 7 单左右，PageHelper 自动生成的 count 语句也要额外处理 `distinct`；
3. 两段式 SQL 条数固定为 2 条：`SELECT id ... LIMIT 20` → `SELECT ... WHERE order_id IN (20 个 id)`，分页语义清晰、明细为空时也不会丢主表行。

## 还没做但可以继续做的

- `t_order(user_id, create_time)` 联合索引：本轮没加，主查询 20 万行全表扫描仍是 22 ms 的主要来源；
- 用 JMeter / wrk 做接口级并发压测，而不是只看 SQL 级耗时。