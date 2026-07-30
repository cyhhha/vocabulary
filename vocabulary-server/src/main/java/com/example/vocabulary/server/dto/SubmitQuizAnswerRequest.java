package com.example.vocabulary.server.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提交当前题答案的请求。
 *
 * @author my
 * @date 2026/07/31
 */
@Data
public class SubmitQuizAnswerRequest {

    /**
     * 用户输入的英文单词。
     */
    @NotNull
    private String answer;
}
