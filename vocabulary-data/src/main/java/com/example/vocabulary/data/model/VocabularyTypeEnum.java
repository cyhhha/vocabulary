package com.example.vocabulary.data.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 可用词库类型。
 *
 * @author my
 * @date 2026/07/29
 */
@Getter
@RequiredArgsConstructor
public enum VocabularyTypeEnum {

    /**
     * 示例词库。
     */
    SAMPLE("示例", "dictionary/sample.json"),

    /**
     * 初中词库。
     */
    JUNIOR_HIGH("初中", "dictionary/junior-high.json"),

    /**
     * 高中词库。
     */
    SENIOR_HIGH("高中", "dictionary/senior-high.json"),

    /**
     * 大学英语四级词库。
     */
    CET4("四级", "dictionary/cet4.json"),

    /**
     * 大学英语六级词库。
     */
    CET6("六级", "dictionary/cet6.json");

    /**
     * 对外展示名称。
     */
    private final String displayName;

    /**
     * classpath 中的词库资源路径。
     */
    private final String resourcePath;
}
