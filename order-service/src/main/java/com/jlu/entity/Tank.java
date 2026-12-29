package com.jlu.entity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("myTank") // 【植入智能芯片：并指定代号为 myTank】
public class Tank {
    private Integer id;
    private  String model;
    private Integer ammo ;
    // 在你的 Tank 类中追加：
    private Integer version;

// 别忘了生成 getVersion() 和 setVersion()

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getVersion() {
        return version;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setAmmo(Integer ammo) {
        this.ammo = ammo;
    }

    public Integer getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public Integer getAmmo() {
        return ammo;
    }

    @Override
    public String toString() {
        return "Tank{" +
                "id=" + id +
                ", model='" + model + '\'' +
                ", ammo=" + ammo +
                '}';
    }
}
