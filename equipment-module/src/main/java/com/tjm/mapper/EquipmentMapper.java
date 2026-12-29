package com.tjm.mapper;

import com.tjm.entity.Equipment;
import org.apache.ibatis.annotations.Select;

public interface EquipmentMapper {

    int deductStockWithVersion(Equipment equip);
    @Select("select * from equipment where id = #{id}")
    public Equipment selectById(Integer id);
}
