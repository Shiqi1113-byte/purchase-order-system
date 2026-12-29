package com.tjm.Controller;

import com.tjm.common.Result;
import com.tjm.entity.WeaponCreateDto;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weapon")
public class WeaponController {
    @PostMapping("/create")
    public Result<String> createWeapon(@RequestBody @Validated WeaponCreateDto dto) {
        return Result.success("创建武器成功！");
    }
}
