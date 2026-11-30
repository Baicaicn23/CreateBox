package com.createbox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CreateBox 启动类。
 * Spring Boot 从这里启动内嵌 Tomcat，并扫描 com.createbox 下的组件。
 */
@SpringBootApplication
public class CreateBoxApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreateBoxApplication.class, args);
    }
}
