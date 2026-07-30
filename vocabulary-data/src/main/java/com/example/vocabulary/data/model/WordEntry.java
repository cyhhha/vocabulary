package com.example.vocabulary.data.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * JSON 中的一条单词记录。
 *
 * @author my
 * @date 2026/07/29
 */
@Data
public class WordEntry {

    @JsonProperty("word")
    private String word;

    @JsonProperty("translations")
    private List<Translation> translations = List.of();

    @JsonProperty("phrases")
    private List<Phrase> phrases = List.of();
}
