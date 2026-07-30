package com.example.vocabulary.server.dto;

import lombok.Value;

/**
 * 新建测试会话的信息。
 *
 * @author my
 * @date 2026/07/30
 */
@Value
public class QuizSessionDTO {

    String quizSessionId;

    Integer totalCount;
}
