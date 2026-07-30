package com.example.vocabulary.server.dto;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建随机单词批次的请求。
 *
 * @author my
 * @date 2026/07/30
 */
@Data
public class CreateWordBatchRequest {

    /**
     * 待抽取的词库类型。
     */
    @NotNull
    private VocabularyTypeEnum vocabularyType;
}
