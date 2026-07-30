package com.example.vocabulary.data.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * JSON 中的单词释义。
 *
 * @author my
 * @date 2026/07/29
 */
@Data
public class Translation {

    @JsonProperty("translation")
    private String translation;

    @JsonProperty("type")
    private String type;
}
