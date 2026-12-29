package com.jlu.entity;

import java.math.BigDecimal;

public class Account {
    private Integer id;
    private String name;
    // 工业规范：凡是涉及金额，绝对不允许使用 double 或 float，必须使用 BigDecimal！
    private BigDecimal balance;

    public Account(Integer id, String name, BigDecimal balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", balance=" + balance +
                '}';
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalance() {
        return balance;
    }
    // TODO: 请你自己生成这三个属性的 Getter、Setter 以及 toString() 方法
}
