package com.example.vocabulary.server.controller;

import com.example.vocabulary.server.dto.CreateWordBatchRequest;
import com.example.vocabulary.server.dto.WordBatchDTO;
import com.example.vocabulary.server.service.WordBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * 随机单词批次接口。
 *
 * @author my
 * @date 2026/07/30
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/word-batches")
public class WordBatchController {

    private final WordBatchService wordBatchService;

    /**
     * 从指定词库随机抽取五个单词。
     *
     * @param request 创建单词批次请求
     * @return 新建的单词批次
     * @throws IOException 词库读取失败时抛出
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WordBatchDTO createWordBatch(
            @Valid @RequestBody CreateWordBatchRequest request
    ) throws IOException {
        return wordBatchService.createWordBatch(request.getVocabularyType());
    }
}
