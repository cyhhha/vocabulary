package com.example.vocabulary.data.service;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;

import java.io.IOException;
import java.util.List;

/**
 * 单词选择服务。
 *
 * @author my
 * @date 2026/07/29
 */
public interface WordSelectionService {

    /**
     * 从指定词库中无放回地随机抽取单词。
     *
     * @param vocabularyType 词库类型，不能为 null
     * @param count 抽取数量，取值范围为 0 到词库大小
     * @return 随机抽取的单词列表
     * @throws NullPointerException vocabularyType 为 null 时抛出
     * @throws IllegalArgumentException count 小于 0 或大于词库大小时抛出
     * @throws IOException 词库读取失败时抛出
     */
    List<WordEntry> selectRandomWords(VocabularyTypeEnum vocabularyType, int count)
            throws IOException;
}
