package com.example.vocabulary.server.dto;

import com.example.vocabulary.data.model.WordEntry;
import lombok.Value;

import java.util.List;

/**
 * 随机单词批次信息。
 *
 * @author my
 * @date 2026/07/30
 */
@Value
public class WordBatchDTO {

    String wordBatchId;

    String vocabularyType;

    Integer totalCount;

    List<WordEntry> words;
}
