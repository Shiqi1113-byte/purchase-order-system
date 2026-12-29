package com.tjm.entity;

import java.util.List;

public class UserVO {
    private Integer id;
    private String userName;
    private Integer balance;
    private List<Order> orderList;
    public void setId(Integer id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.userName = username;
    }

    public void setBalance(Integer balance) {
        this.balance = balance;
    }

    public void setListOrder(List<Order> listOrder) {
        orderList = listOrder;
    }

    public Integer getId() {
        return id;
    }

    public String getUsername() {
        return userName;
    }

    public Integer getBalance() {
        return balance;
    }

    public List<Order> getListOrder() {
        return orderList;
    }
}
