package com.jlu.mapper;

import com.jlu.entity.Weapon;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface WeaponMapper {
    // ⚡ 核心逻辑：根据坦克的 ID，去武器库把属于它的所有武器全捞出来
    @Select("SELECT * FROM t_weapon WHERE tank_id = #{tankId}")
    List<Weapon> selectByTankId(Integer tankId);
    @Select("SELECT * FROM t_weapon WHERE id = #{id}")
    Weapon selectById(Integer id);
}