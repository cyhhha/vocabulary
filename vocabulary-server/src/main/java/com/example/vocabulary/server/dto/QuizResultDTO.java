package com.example.vocabulary.server.dto;

import lombok.Value;

/**
 * 单词测试最终结果。
 *
 * @author my
 * @date 2026/07/31
 */
@Value
public class QuizResultDTO {

    Integer passedCount;

    Integer totalCount;
}
