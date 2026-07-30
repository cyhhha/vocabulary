package com.example.vocabulary.server.service;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.server.dto.WordBatchDTO;
import com.example.vocabulary.server.model.WordBatch;

import java.io.IOException;
import java.util.Optional;

/**
 * 随机单词批次服务。
 *
 * @author my
 * @date 2026/07/30
 */
public interface WordBatchService {

    /**
     * 从指定词库随机抽取五个单词并保存批次。
     *
     * @param vocabularyType 词库类型
     * @return 新建的单词批次
     * @throws IOException 词库读取失败时抛出
     */
    WordBatchDTO createWordBatch(VocabularyTypeEnum vocabularyType)
            throws IOException;

    /**
     * 根据编号查询单词批次。
     *
     * @param wordBatchId 单词批次编号
     * @return 对应的单词批次，不存在时返回空
     */
    Optional<WordBatch> findWordBatch(String wordBatchId);
}
