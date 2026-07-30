package com.example.vocabulary.server.model;

import com.example.vocabulary.data.model.WordEntry;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 保存在服务端内存中的测试会话。
 *
 * @author my
 * @date 2026/07/30
 */
@Getter
@ToString(exclude = "words")
@RequiredArgsConstructor
public class QuizSession {

    private final String quizSessionId;

    private final String wordBatchId;

    private final List<WordEntry> words;

    private int currentQuestionIndex;

    private int passedCount;

    /**
     * 记录当前题结果并推进到下一题。
     *
     * @param correct 当前题是否回答正确
     */
    public void recordAnswer(boolean correct) {
        if (correct) {
            passedCount++;
        }
        currentQuestionIndex++;
    }
}
