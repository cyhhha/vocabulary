package com.example.vocabulary.server.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 可选词库信息。
 *
 * @author my
 * @date 2026/07/30
 */
@Getter
@RequiredArgsConstructor
public class VocabularyTypeDTO {

    private final String type;

    private final String displayName;
}
