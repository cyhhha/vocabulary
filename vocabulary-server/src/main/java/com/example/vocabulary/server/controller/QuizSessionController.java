package com.example.vocabulary.server.controller;

import com.example.vocabulary.server.dto.CreateQuizSessionRequest;
import com.example.vocabulary.server.dto.QuizAnswerDTO;
import com.example.vocabulary.server.dto.QuizQuestionDTO;
import com.example.vocabulary.server.dto.QuizResultDTO;
import com.example.vocabulary.server.dto.QuizSessionDTO;
import com.example.vocabulary.server.dto.SubmitQuizAnswerRequest;
import com.example.vocabulary.server.service.QuizSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * 单词测试会话接口。
 *
 * @author my
 * @date 2026/07/30
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/quiz-sessions")
public class QuizSessionController {

    private final QuizSessionService quizSessionService;

    /**
     * 根据单词批次创建测试会话。
     *
     * @param request 创建测试会话请求
     * @return 新建的测试会话
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizSessionDTO createQuizSession(
            @Valid @RequestBody CreateQuizSessionRequest request
    ) {
        return quizSessionService.createQuizSession(request.getWordBatchId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Word batch not found"
                ));
    }

    /**
     * 获取测试会话的当前题目。
     *
     * @param quizSessionId 测试会话编号
     * @return 当前题目
     */
    @GetMapping("/{quizSessionId}/questions/current")
    public QuizQuestionDTO getCurrentQuestion(
            @PathVariable String quizSessionId
    ) {
        return quizSessionService.getCurrentQuestion(quizSessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quiz session or current question not found"
                ));
    }

    /**
     * 提交当前题答案。
     *
     * @param quizSessionId 测试会话编号
     * @param questionNumber 题号
     * @param request 答案请求
     * @return 当前题结果
     */
    @PostMapping(
            "/{quizSessionId}/questions/{questionNumber}/answer"
    )
    public QuizAnswerDTO submitAnswer(
            @PathVariable String quizSessionId,
            @PathVariable int questionNumber,
            @Valid @RequestBody SubmitQuizAnswerRequest request
    ) {
        return quizSessionService.submitAnswer(
                        quizSessionId,
                        questionNumber,
                        request.getAnswer()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quiz session or question not found"
                ));
    }

    /**
     * 获取测试最终结果。
     *
     * @param quizSessionId 测试会话编号
     * @return 测试结果
     */
    @GetMapping("/{quizSessionId}/result")
    public QuizResultDTO getQuizResult(
            @PathVariable String quizSessionId
    ) {
        return quizSessionService.getQuizResult(quizSessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quiz session not found or not completed"
                ));
    }
}
