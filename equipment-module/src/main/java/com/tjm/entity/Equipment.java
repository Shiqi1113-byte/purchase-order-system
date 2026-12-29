package com.tjm.entity;

public class Equipment {
    private Integer id;
    private Integer categoryId; // 外键
    private String equipName;
    private Integer stock;
    private Integer version;

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getVersion() {
        return version;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public void setEquipName(String equipName) {
        this.equipName = equipName;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getId() {
        return id;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public String getEquipName() {
        return equipName;
    }

    public Integer getStock() {
        return stock;
    }
}
