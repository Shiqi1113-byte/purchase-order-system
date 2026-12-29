package com.jlu.controller;

import com.jlu.common.Result;
import com.jlu.entity.User;
import com.jlu.mapper.UserMapper;
import com.jlu.service.UserService;
import com.jlu.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<String> login(@RequestBody User user) {

        // 1. 调用 Service 去校验账号密码
        // 假设 login 方法如果密码不对会抛出异常，如果对了，返回完整的数据库用户信息
        User dbUser = userService.login(user.getUsername(), user.getPassword());
        // 2. 准备要塞进 Token 里的数据 (Payload)
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", dbUser.getId());
        claims.put("username", dbUser.getUsername());
        // 3. 调用我们的【印钞机】发证
        String token = JwtUtil.generateToken(claims);

        // 4. 把印好的 Token 放进标准盒子里，发给前端
        return Result.success(token);
    }
}
