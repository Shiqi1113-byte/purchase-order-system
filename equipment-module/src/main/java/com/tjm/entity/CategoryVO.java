package com.tjm.entity;

import java.util.List;

public class CategoryVO
{private Integer id;
    private String categoryName;
    private List<Equipment> equipmentList;

    public void setId(Integer id) {
        this.id = id;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setEquipmentList(List<Equipment> equipmentList) {
        this.equipmentList = equipmentList;
    }

    public Integer getId() {
        return id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public List<Equipment> getEquipmentList() {
        return equipmentList;
    }
}
