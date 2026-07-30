package com.example.vocabulary.server.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建测试会话的请求。
 *
 * @author my
 * @date 2026/07/30
 */
@Data
public class CreateQuizSessionRequest {

    /**
     * 已抽取的单词批次编号。
     */
    @NotBlank
    private String wordBatchId;
}
