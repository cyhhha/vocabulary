package com.example.vocabulary.server.dto;

import com.example.vocabulary.data.model.WordEntry;
import lombok.Value;

/**
 * 当前题的答题结果。
 *
 * @author my
 * @date 2026/07/31
 */
@Value
public class QuizAnswerDTO {

    Integer questionNumber;

    Boolean correct;

    Boolean completed;

    WordEntry word;
}
