package com.tjm.mapper;

import com.tjm.entity.CategoryQueryDto;
import com.tjm.entity.CategoryVO;

import java.util.List;

public interface CategoryMapper {
    // 供 Service 调用的主查询
    List<CategoryVO> selectCategoryWithEquipment(CategoryQueryDto queryDto);
}