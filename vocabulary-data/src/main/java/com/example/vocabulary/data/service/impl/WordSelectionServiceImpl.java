package com.example.vocabulary.data.service.impl;

import com.example.vocabulary.data.loader.JsonVocabularyLoader;
import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import com.example.vocabulary.data.service.WordSelectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * {@link WordSelectionService} 的默认实现。
 *
 * @author my
 * @date 2026/07/29
 */
public class WordSelectionServiceImpl implements WordSelectionService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(WordSelectionServiceImpl.class);

    private final JsonVocabularyLoader vocabularyLoader = new JsonVocabularyLoader();

    /**
     * {@inheritDoc}
     */
    @Override
    public List<WordEntry> selectRandomWords(
            VocabularyTypeEnum vocabularyType,
            int count
    ) throws IOException {
        Objects.requireNonNull(vocabularyType, "vocabularyType must not be null");
        if (count < 0) {
            throw new IllegalArgumentException("count must not be negative");
        }

        List<WordEntry> wordEntries = vocabularyLoader.load(vocabularyType);
        if (count > wordEntries.size()) {
            throw new IllegalArgumentException("count must not exceed vocabulary size");
        }

        List<WordEntry> shuffledWordEntries = new ArrayList<>(wordEntries);
        Collections.shuffle(shuffledWordEntries);
        List<WordEntry> selectedWordEntries =
                new ArrayList<>(shuffledWordEntries.subList(0, count));

        if (LOGGER.isInfoEnabled()) {
            LOGGER.info(
                    "Selected random words, vocabularyType: {}, count: {}",
                    vocabularyType,
                    count
            );
        }
        return selectedWordEntries;
    }
}
