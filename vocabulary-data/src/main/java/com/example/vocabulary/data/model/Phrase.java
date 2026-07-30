package com.example.vocabulary.data.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * JSON 中的单词短语。
 *
 * @author my
 * @date 2026/07/29
 */
@Data
public class Phrase {

    @JsonProperty("phrase")
    private String phrase;

    @JsonProperty("translation")
    private String translation;
}
