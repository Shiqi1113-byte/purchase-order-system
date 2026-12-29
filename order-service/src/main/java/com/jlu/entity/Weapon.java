package com.jlu.entity;


import java.math.BigDecimal;
import java.sql.PreparedStatement;

public class Weapon {
    private Integer id;
    private String name;
    private Integer damage;
    private Integer tankId;
    private BigDecimal price;

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getDamage() {
        return damage;
    }

    public Integer getTankId() {
        return tankId;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDamage(Integer damage) {
        this.damage = damage;
    }

    public void setTankId(Integer tankId) {
        this.tankId = tankId;
    }

    @Override
    public String toString() {
        return "Weapon{" +
                " id=" + id +
                ", name='" + name + '\'' +
                ", damage=" + damage +
                ", tankId=" + tankId +
                '}';
    }
    // 请你自己用 IDEA 生成一下 Getter、Setter 和 toString
}