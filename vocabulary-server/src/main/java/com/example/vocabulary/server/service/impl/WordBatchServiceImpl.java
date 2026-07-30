package com.example.vocabulary.server.service.impl;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import com.example.vocabulary.data.service.WordSelectionService;
import com.example.vocabulary.server.dto.WordBatchDTO;
import com.example.vocabulary.server.model.WordBatch;
import com.example.vocabulary.server.service.WordBatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@link WordBatchService} 的默认实现。
 *
 * @author my
 * @date 2026/07/30
 */
@Service
@RequiredArgsConstructor
public class WordBatchServiceImpl implements WordBatchService {

    private static final int WORD_BATCH_SIZE = 5;

    private final WordSelectionService wordSelectionService;

    private final Map<String, WordBatch> wordBatchMap = new ConcurrentHashMap<>();

    /**
     * {@inheritDoc}
     */
    @Override
    public WordBatchDTO createWordBatch(VocabularyTypeEnum vocabularyType)
            throws IOException {
        List<WordEntry> selectedWords = wordSelectionService.selectRandomWords(
                vocabularyType,
                WORD_BATCH_SIZE
        );

        String wordBatchId = UUID.randomUUID().toString();
        WordBatch wordBatch = new WordBatch(
                wordBatchId,
                vocabularyType,
                List.copyOf(selectedWords)
        );
        wordBatchMap.put(wordBatchId, wordBatch);
        return new WordBatchDTO(
                wordBatch.getWordBatchId(),
                wordBatch.getVocabularyType().name(),
                wordBatch.getWords().size(),
                wordBatch.getWords()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<WordBatch> findWordBatch(String wordBatchId) {
        return Optional.ofNullable(wordBatchMap.get(wordBatchId));
    }
}
