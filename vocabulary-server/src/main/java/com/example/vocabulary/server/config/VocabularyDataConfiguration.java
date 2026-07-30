package com.example.vocabulary.server.config;

import com.example.vocabulary.data.service.WordSelectionService;
import com.example.vocabulary.data.service.impl.WordSelectionServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 词库数据模块配置。
 *
 * @author my
 * @date 2026/07/30
 */
@Configuration
public class VocabularyDataConfiguration {

    /**
     * 注册随机单词选择服务。
     *
     * @return 随机单词选择服务
     */
    @Bean
    public WordSelectionService wordSelectionService() {
        return new WordSelectionServiceImpl();
    }
}
