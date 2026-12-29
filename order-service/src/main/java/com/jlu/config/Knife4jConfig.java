package com.jlu.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("坦克兵工厂 API 雷达系统")
                        .version("1.0.0")
                        .description("由指挥官亲自部署的全自动化接口控制面板"));


    }
}