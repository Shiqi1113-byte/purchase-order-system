package com.tjm.entity;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class WeaponCreateDto {
    @NotBlank(message = "武器名称不能为空")
    private String weaponName;
    @NotNull(message = "武器伤害不能为空")
    @Min(value = 10, message = "伤害值必须在 10 到 10000 之间")
    @Max(value = 10000, message = "伤害值必须在 10 到 10000 之间")
    private Integer damage;
    @NotNull(message = "武器类型不能为空,且只能是 1 或 2")
    @Min(value = 1, message = "武器类型只能是 1 或 2")
    @Max(value = 2, message = "武器类型只能是 1 或 2")
    private Integer type;

    public void setWeaponName(String weaponName) {
        this.weaponName = weaponName;
    }

    public void setDamage(Integer damage) {
        this.damage = damage;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getWeaponName() {
        return weaponName;
    }

    public Integer getDamage() {
        return damage;
    }

    public Integer getType() {
        return type;
    }
}
