package com.jlu.entity;

public class OrderDetail {
    private Integer id;
    private Integer orderId;
    private Integer weaponId;
    private Integer buyNum;

    @Override
    public String toString() {
        return "OrderDetail{" +
                " id=" + id +
                ", orderId=" + orderId +
                ", buyNum=" + buyNum +
                ", weaponId=" + weaponId +
                '}';
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public void setBuyNum(Integer buyNum) {
        this.buyNum = buyNum;
    }

    public void setWeaponId(Integer weaponId) {
        this.weaponId = weaponId;
    }

    public Integer getId() {
        return id;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public Integer getBuyNum() {
        return buyNum;
    }

    public Integer getWeaponId() {
        return weaponId;
    }
}
