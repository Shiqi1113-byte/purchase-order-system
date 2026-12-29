package com.tjm.entity;

public class CategoryQueryDto {
    private String categoryName; // 分类名称 (可能为空，如果不为空，需要进行模糊查询)
    private Integer minStock;    // 装备的最低库存要求 (例如传 50，则该分类下库存<50的装备不显示)
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    // ... getter/setter

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setMinStock(Integer minStock) {
        this.minStock = minStock;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Integer getMinStock() {
        return minStock;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }
}