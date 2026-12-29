package com.jlu.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
public class JwtUtil {

    // 【核心机密】：这是服务器端的私钥，绝对不能泄露！
    // 现实中这个词会极其复杂，并且配置在环境变量里，这里我们随便写一个
    private static final String SECRET_KEY = "JilinUniversity_CS_Secret";

    // 凭证有效时间：假设设置为 12 小时 (单位：毫秒)
    private static final long EXPIRE_TIME = 12 * 60 * 60 * 1000;

    /**
     * 【发证机】：接收业务数据，生成 JWT 字符串
     */
    public static String generateToken(Map<String, Object> claims) {
        return JWT.create()
                .withClaim("claims", claims) // 把需要记住的数据（比如用户ID、用户名）塞进载荷里
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRE_TIME)) // 设置过期时间
                .sign(Algorithm.HMAC256(SECRET_KEY)); // 使用私钥进行 HMAC256 签名加密
    }

    /**
     * 【验钞机】：接收前端传来的 Token，解析出里面的数据。
     * 如果 Token 已经被篡改，或者已经过期，这行代码会直接抛出异常！
     */
    public static Map<String, Object> parseToken(String token) {
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET_KEY))
                .build()
                .verify(token);
        return decodedJWT.getClaim("claims").asMap();
    }
    public static void main(String[] args) {
        // 1. 模拟用户登录成功，我们要把他的信息塞进 Token 里
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", 1);
        userInfo.put("username", "zhangsan");

        // 2. 调用发证机，生成 Token
        String token = generateToken(userInfo);
        System.out.println("====== 生成的通行证（Token） ======");
        System.out.println(token);

        // 3. 模拟服务器接收到了 Token，调用验钞机解析
        Map<String, Object> parsedInfo = parseToken(token);
        System.out.println("====== 验钞机解析出的数据 ======");
        System.out.println(parsedInfo);
    }
}