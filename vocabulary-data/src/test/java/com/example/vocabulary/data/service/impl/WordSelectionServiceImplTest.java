package com.example.vocabulary.data.service.impl;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import com.example.vocabulary.data.service.WordSelectionService;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link WordSelectionServiceImpl} 的单元测试。
 *
 * @author my
 * @date 2026/07/29
 */
class WordSelectionServiceImplTest {

    private final WordSelectionService wordSelectionService =
            new WordSelectionServiceImpl();

    @Test
    void shouldSelectRequestedNumberOfRandomWords() throws IOException {
        List<WordEntry> selectedWordEntries = wordSelectionService.selectRandomWords(
                VocabularyTypeEnum.SAMPLE,
                5
        );

        assertAll(
                () -> assertEquals(5, selectedWordEntries.size()),
                () -> assertEquals(5, new HashSet<>(selectedWordEntries).size())
        );
    }

    @Test
    void shouldReturnEmptyListWhenCountIsZero() throws IOException {
        List<WordEntry> selectedWordEntries = wordSelectionService.selectRandomWords(
                VocabularyTypeEnum.SAMPLE,
                0
        );

        assertTrue(selectedWordEntries.isEmpty());
    }

    @Test
    void shouldRejectInvalidArguments() {
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> wordSelectionService.selectRandomWords(null, 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> wordSelectionService.selectRandomWords(
                                VocabularyTypeEnum.SAMPLE,
                                -1
                        )),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> wordSelectionService.selectRandomWords(
                                VocabularyTypeEnum.SAMPLE,
                                21
                        ))
        );
    }
}
