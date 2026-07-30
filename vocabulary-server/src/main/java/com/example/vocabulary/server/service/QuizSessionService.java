package com.example.vocabulary.server.service;

import com.example.vocabulary.server.dto.QuizAnswerDTO;
import com.example.vocabulary.server.dto.QuizQuestionDTO;
import com.example.vocabulary.server.dto.QuizResultDTO;
import com.example.vocabulary.server.dto.QuizSessionDTO;

import java.util.Optional;

/**
 * 单词测试会话服务。
 *
 * @author my
 * @date 2026/07/30
 */
public interface QuizSessionService {

    /**
     * 根据单词批次创建测试会话。
     *
     * @param wordBatchId 单词批次编号
     * @return 新建的测试会话，单词批次不存在时返回空
     */
    Optional<QuizSessionDTO> createQuizSession(String wordBatchId);

    /**
     * 获取测试会话的当前题目。
     *
     * @param quizSessionId 测试会话编号
     * @return 当前题目，会话不存在或测试结束时返回空
     */
    Optional<QuizQuestionDTO> getCurrentQuestion(String quizSessionId);

    /**
     * 提交当前题答案。
     *
     * @param quizSessionId 测试会话编号
     * @param questionNumber 题号
     * @param answer 用户输入的英文单词
     * @return 当前题结果，会话或题号无效时返回空
     */
    Optional<QuizAnswerDTO> submitAnswer(
            String quizSessionId,
            int questionNumber,
            String answer
    );

    /**
     * 获取已完成测试的最终结果。
     *
     * @param quizSessionId 测试会话编号
     * @return 测试结果，会话不存在或测试未完成时返回空
     */
    Optional<QuizResultDTO> getQuizResult(String quizSessionId);
}
