package com.carpet;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 藏毯销售平台启动类
 */
@SpringBootApplication
@MapperScan("com.carpet.mapper")
public class CarpetPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarpetPlatformApplication.class, args);
        System.out.println("=== 藏毯销售平台启动成功 ===");
        System.out.println("=== 后端地址: http://localhost:8080 ===");
    }
}
