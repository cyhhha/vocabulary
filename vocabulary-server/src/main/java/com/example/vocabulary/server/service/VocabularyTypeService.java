package com.example.vocabulary.server.service;

import com.example.vocabulary.server.dto.VocabularyTypeDTO;

import java.util.List;

/**
 * 词库类型服务。
 *
 * @author my
 * @date 2026/07/30
 */
public interface VocabularyTypeService {

    /**
     * 查询系统支持的词库类型。
     *
     * @return 可选词库列表
     */
    List<VocabularyTypeDTO> listVocabularyTypes();
}
