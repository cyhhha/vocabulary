package com.example.vocabulary.server.controller;

import com.example.vocabulary.server.dto.VocabularyTypeDTO;
import com.example.vocabulary.server.service.VocabularyTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 词库类型接口。
 *
 * @author my
 * @date 2026/07/30
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/vocabulary-types")
public class VocabularyTypeController {

    private final VocabularyTypeService vocabularyTypeService;

    /**
     * 获取系统支持的词库类型。
     *
     * @return 可选词库列表
     */
    @GetMapping
    public List<VocabularyTypeDTO> listVocabularyTypes() {
        return vocabularyTypeService.listVocabularyTypes();
    }
}
