# -*- coding: utf-8 -*-
"""项目一（采购与订单管理系统）查询耗时对比脚本 —— 可复现简历中的数字。

做的事：在独立的 resume_bench 库中按原表结构(t_order / t_order_detail)造
200,000 条订单 + 600,000 条明细(每单 3 条)，然后对比：
  A 无索引 + <collection select> 嵌套子查询：1 条主查询 + 20 条明细子查询（1+20）
  B 给 t_order_detail.order_id 建索引后再跑同样的 1+20
  C 单条 LEFT JOIN 一次查回
  D 两段式：先分页取主键，再 WHERE order_id IN (...) 批量查明细
  F 写入：20 条明细逐条 insert  vs  <foreach> 单条多值 insert
用法：改好顶部 MYSQL 路径与账号后执行  python bench/query_bench.py
不会触碰任何已有数据库（只操作 resume_bench）。
"""
import subprocess, sys, statistics

MYSQL = r"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
BASE = [MYSQL, "-uroot", "-p123456", "-N", "-B", "--default-character-set=utf8mb4", "-D", "resume_bench"]


def run(sql):
    p = subprocess.run(BASE, input=sql.encode("utf-8"), stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    out = p.stdout.decode("utf-8", "ignore")
    if p.returncode != 0:
        print(p.stderr.decode("utf-8", "ignore")); sys.exit(1)
    return out


def profile(statements, repeat=5):
    """同一连接内执行并读 SHOW PROFILES，返回每条语句耗时(ms)。"""
    sql = ["SET profiling = 1;", "SET profiling_history_size = 500;"]
    for _ in range(repeat):
        sql += statements
    sql.append("SHOW PROFILES;")
    durs = []
    for line in run("\n".join(sql)).splitlines():
        parts = line.split("\t")
        if len(parts) >= 3 and parts[0].isdigit() and parts[2][:6].upper() in ("SELECT", "INSERT", "UPDATE", "DELETE"):
            durs.append(float(parts[1]) * 1000)
    return durs


def med(xs):
    return round(statistics.median(xs), 2)


BUILD = """
DROP DATABASE IF EXISTS resume_bench;
CREATE DATABASE resume_bench DEFAULT CHARSET utf8mb4;
USE resume_bench;
CREATE TABLE t_order (
  id int NOT NULL AUTO_INCREMENT, user_id int NOT NULL,
  total_amount decimal(10,2) NOT NULL, create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)) ENGINE=InnoDB;
CREATE TABLE t_order_detail (
  id int NOT NULL AUTO_INCREMENT, order_id int NOT NULL,
  weapon_id int NOT NULL, buy_num int NOT NULL, PRIMARY KEY (id)) ENGINE=InnoDB;
SET SESSION cte_max_recursion_depth = 1000000;
INSERT INTO t_order(id,user_id,total_amount,create_time)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n < 200000)
SELECT n, (n % 5000) + 1, ROUND(RAND()*2000 + 50, 2), NOW() - INTERVAL (200000 - n) SECOND FROM seq;
INSERT INTO t_order_detail(order_id, weapon_id, buy_num)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n < 600000)
SELECT FLOOR((n - 1) / 3) + 1, (n % 6) + 1, (n % 5) + 1 FROM seq;
ANALYZE TABLE t_order, t_order_detail;
"""

print(">> 造数 20 万订单 / 60 万明细 ...")
run(BUILD)

MAIN = "SELECT id, user_id, total_amount, create_time FROM t_order WHERE user_id = 88 ORDER BY create_time DESC LIMIT 20;"
DETAIL = "SELECT id, order_id, weapon_id, buy_num FROM t_order_detail WHERE order_id = {oid} ORDER BY id ASC;"
PAGE_IDS = [int(x) for x in run("SELECT id FROM t_order WHERE user_id = 88 ORDER BY create_time DESC LIMIT 20;").split()]
NESTED = [MAIN] + [DETAIL.format(oid=i) for i in PAGE_IDS]

raw = profile(NESTED)
a = [sum(raw[i*21:(i+1)*21]) for i in range(5)]
print("A 无索引 1+20 合计ms:", [round(x, 1) for x in a], "中位:", round(statistics.median(a), 1))
print("  单条明细:", med(raw[4*21+1:4*21+21]), "ms")
print("  EXPLAIN:", run("EXPLAIN SELECT id FROM t_order_detail WHERE order_id=195087;").strip().replace("\t", " | "))

run("CREATE INDEX idx_detail_order_id ON t_order_detail(order_id); ANALYZE TABLE t_order_detail;")

raw = profile(NESTED)
b = [sum(raw[i*21:(i+1)*21]) for i in range(5)]
print("B 有索引 1+20 合计ms:", [round(x, 1) for x in b], "中位:", round(statistics.median(b), 1))
print("  单条明细:", med(raw[4*21+1:4*21+21]), "ms")
print("  EXPLAIN:", run("EXPLAIN SELECT id FROM t_order_detail WHERE order_id=195087;").strip().replace("\t", " | "))

JOIN = ("SELECT o.id, o.user_id, o.total_amount, o.create_time, d.id, d.weapon_id, d.buy_num "
        "FROM t_order o LEFT JOIN t_order_detail d ON o.id = d.order_id "
        "WHERE o.user_id = 88 ORDER BY o.create_time DESC, d.id ASC LIMIT 60;")
print("C LEFT JOIN 单条(ms):", med(profile([JOIN])))

IN_Q = ("SELECT id, order_id, weapon_id, buy_num FROM t_order_detail WHERE order_id IN ("
        + ",".join(map(str, PAGE_IDS)) + ") ORDER BY id ASC;")
raw = profile([MAIN, IN_Q])
d = [raw[i*2] + raw[i*2+1] for i in range(5)]
print("D 两段式合计ms:", [round(x, 2) for x in d], "中位:", med(d), " IN 明细:", med([raw[i*2+1] for i in range(5)]))

INS_BATCH = "INSERT INTO t_order_detail(order_id, weapon_id, buy_num) VALUES " + ",".join(["(999999, 1, 1)"]*20) + ";"
INS_ONE = "INSERT INTO t_order_detail(order_id, weapon_id, buy_num) VALUES (999999, 1, 1);"
print("F 单条多值 insert 20 行(ms):", med(profile([INS_BATCH])), " 逐条 20 次合计(ms):", round(med(profile([INS_ONE]*20)) * 20, 2))
run("DELETE FROM t_order_detail WHERE order_id=999999;")
