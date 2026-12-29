package com.tjm.entity;

public class User {
    private Integer id;
    private String userName;
    private Integer balance;

    public void setId(Integer id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.userName = username;
    }

    public void setBalance(Integer balance) {
        this.balance = balance;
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
}
