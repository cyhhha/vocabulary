package com.example.vocabulary.server.model;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import lombok.Value;

import java.util.List;

/**
 * 保存在服务端内存中的随机单词批次。
 *
 * @author my
 * @date 2026/07/30
 */
@Value
public class WordBatch {

    String wordBatchId;

    VocabularyTypeEnum vocabularyType;

    List<WordEntry> words;
}
