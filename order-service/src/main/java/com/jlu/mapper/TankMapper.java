package com.jlu.mapper;

import com.jlu.entity.Tank;
import com.jlu.entity.TankVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface TankMapper {
    @Select("SELECT * FROM t_tank")
    public List<Tank> selectAll();

    @Insert("INSERT INTO t_tank(model, ammo) VALUES(#{model}, #{ammo})")
    public int insertTank(Tank tank);

    @Update("UPDATE t_tank SET model=#{model}, ammo=#{ammo} WHERE id=#{id}")
    public int updateTank(Tank tank);

    @Delete("DELETE FROM t_tank WHERE id=#{id}")
    public int deleteTank(Integer id);

    // 1. 先查出坦克本体的基础数据
    @Select("SELECT id AS tank_id, model AS tank_model FROM t_tank WHERE id = #{id}")
    @Results({
            // 从 ResultSet 中的 "tank_id" 列取出值，赋值给 Java 的 tankId 属性
            @Result(property = "tankId", column = "tank_id"),
            @Result(property = "tankModel", column = "tank_model"),

            // 提取本结果集里的 "tank_id" 的值，传给底下的 selectByTankId 方法
            @Result(property = "weaponList", column = "tank_id",
                    many = @Many(select = "com.jlu.mapper.WeaponMapper.selectByTankId"))
    })
    TankVO getTankWithWeapons(Integer id);
    // 使用 LEFT JOIN + XML 映射的高性能查询方案
    TankVO getTankWithWeaponsLeftJoin(Integer id);

    @Update("UPDATE t_tank " +
            "SET ammo = ammo - #{buyNum}, " +     // 扣减库存 (假设你的库存字段是 ammo)
            "    version = version + 1 " +        // 基因突变：版本号强制推进
            "WHERE id = #{tankId} " +
            "  AND version = #{oldVersion} " +    // 🔒 核心锁眼：比对暗号
            "  AND ammo >= #{buyNum}")            // 🛡️ 终极防御：绝不允许扣成负数
    int deductammo(@Param("tankId") Integer tankId,
                    @Param("buyNum") Integer buyNum,
                    @Param("oldVersion") Integer oldVersion);
}
