package com.example.vocabulary.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 单词学习系统服务端启动类。
 *
 * @author my
 * @date 2026/07/29
 */
@SpringBootApplication
public class VocabularyServerApplication {

    /**
     * 启动 Spring Boot 应用。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(VocabularyServerApplication.class, args);
    }
}
