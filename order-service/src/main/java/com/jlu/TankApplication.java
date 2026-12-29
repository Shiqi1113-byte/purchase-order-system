package com.jlu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

// 【终极核按钮】：这个注解等于 @Configuration + @ComponentScan + 自动装配黑魔法！
@SpringBootApplication
// 依然保留 MyBatis 的炮管扫描雷达
@MapperScan("com.jlu.mapper")
public class TankApplication {

    public static void main(String[] args) {
        // 这行代码一跑，整个内置的 Tomcat 服务器、数据库连接池、MyBatis 代理对象，瞬间全部启动！
        ApplicationContext context = SpringApplication.run(TankApplication.class, args);

        System.out.println("====== Spring Boot 现代化装甲集群已启动！ ======");
    }
}