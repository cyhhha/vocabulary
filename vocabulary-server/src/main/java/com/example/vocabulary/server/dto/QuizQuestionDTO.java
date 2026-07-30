package com.example.vocabulary.server.dto;

import com.example.vocabulary.data.model.Translation;
import lombok.Value;

import java.util.List;

/**
 * 单词测试题目信息。
 *
 * @author my
 * @date 2026/07/30
 */
@Value
public class QuizQuestionDTO {

    Integer questionNumber;

    Integer totalCount;

    List<Translation> translations;
}
