package com.tjm.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tjm.entity.CategoryQueryDto;
import com.tjm.entity.CategoryVO;
import com.tjm.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);
    @Autowired
    private CategoryMapper categoryMapper;
    @Transactional
    public PageInfo<CategoryVO> getCategories(CategoryQueryDto queryDto) {
        // 你的物理代码
        PageHelper.startPage(queryDto.getPageNum(), queryDto.getPageSize());
        List<CategoryVO>listCategoryVO= categoryMapper.selectCategoryWithEquipment(queryDto);
        PageInfo<CategoryVO> pageInfo = new PageInfo<>(listCategoryVO);
        return pageInfo;
    }
}
