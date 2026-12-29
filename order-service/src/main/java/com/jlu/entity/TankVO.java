package com.jlu.entity;

import java.util.List;

public class TankVO {
    private Integer tankId;      // 绝对不叫 id
    private String tankModel;
    private List<Weapon> weaponList;

    @Override
    public String toString() {
        return "TankVO{" +
                " tankId=" + tankId +
                ", tankModel='" + tankModel + '\'' +
                ", weaponList=" + weaponList +
                '}';
    }

    public void setTankId(Integer tankId) {
        this.tankId = tankId;
    }

    public void setTankModel(String tankModel) {
        this.tankModel = tankModel;
    }

    public void setWeaponList(List<Weapon> weaponList) {
        this.weaponList = weaponList;
    }

    public Integer getTankId() {
        return tankId;
    }

    public String getTankModel() {
        return tankModel;
    }

    public List<Weapon> getWeaponList() {
        return weaponList;
    }
}