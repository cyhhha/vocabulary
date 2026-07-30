package com.example.vocabulary.server.service.impl;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.server.dto.VocabularyTypeDTO;
import com.example.vocabulary.server.service.VocabularyTypeService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * {@link VocabularyTypeService} 的默认实现。
 *
 * @author my
 * @date 2026/07/30
 */
@Service
public class VocabularyTypeServiceImpl implements VocabularyTypeService {

    private static final List<VocabularyTypeDTO> VOCABULARY_TYPES =
            Arrays.stream(VocabularyTypeEnum.values())
                    .map(vocabularyType -> new VocabularyTypeDTO(
                            vocabularyType.name(),
                            vocabularyType.getDisplayName()
                    ))
                    .toList();

    /**
     * {@inheritDoc}
     */
    @Override
    public List<VocabularyTypeDTO> listVocabularyTypes() {
        return VOCABULARY_TYPES;
    }
}
