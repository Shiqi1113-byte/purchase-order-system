-- equipment-module 对应的两张表（t_category / t_equipment）
-- 说明：本地实训时这两张表只在 MyBatis 练习中出现过，未在本机建过；
--       这里按实体字段（Equipment: id/categoryId/equipName/stock/version；CategoryVO: id/categoryName）
--       与 UserMapper.xml 的查询语句整理，供参考，未做运行验证。

CREATE DATABASE IF NOT EXISTS spring_combat DEFAULT CHARSET utf8mb4;
USE spring_combat;

CREATE TABLE IF NOT EXISTS t_category (
  id            INT NOT NULL AUTO_INCREMENT,
  category_name VARCHAR(50) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_equipment (
  id          INT NOT NULL AUTO_INCREMENT,
  category_id INT NOT NULL,
  equipName   VARCHAR(50) NOT NULL,   -- 列名与 UserMapper.xml 中 `equipName` 保持一致
  stock       INT NOT NULL DEFAULT 0,
  version     INT NOT NULL DEFAULT 0, -- 乐观锁版本号，EquipmentMapper.deductStockWithVersion 使用
  PRIMARY KEY (id),
  KEY idx_equipment_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;