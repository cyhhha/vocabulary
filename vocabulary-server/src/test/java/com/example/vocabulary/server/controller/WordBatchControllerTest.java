package com.example.vocabulary.server.controller;

import com.example.vocabulary.data.model.Translation;
import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import com.example.vocabulary.data.service.WordSelectionService;
import com.example.vocabulary.server.service.impl.WordBatchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link WordBatchController} 的单元测试。
 *
 * @author my
 * @date 2026/07/30
 */
class WordBatchControllerTest {

    private WordSelectionService wordSelectionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        wordSelectionService = mock(WordSelectionService.class);
        WordBatchServiceImpl wordBatchService =
                new WordBatchServiceImpl(wordSelectionService);
        WordBatchController wordBatchController =
                new WordBatchController(wordBatchService);
        mockMvc = MockMvcBuilders.standaloneSetup(wordBatchController)
                .build();
    }

    @Test
    void shouldCreateWordBatchWithFiveCompleteWords() throws Exception {
        when(wordSelectionService.selectRandomWords(
                VocabularyTypeEnum.JUNIOR_HIGH,
                5
        )).thenReturn(createWordEntries());

        mockMvc.perform(post("/api/v1/word-batches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vocabularyType": "JUNIOR_HIGH"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.wordBatchId").isNotEmpty())
                .andExpect(jsonPath("$.vocabularyType").value("JUNIOR_HIGH"))
                .andExpect(jsonPath("$.totalCount").value(5))
                .andExpect(jsonPath("$.words.length()").value(5))
                .andExpect(jsonPath("$.words[0].word").value("ability"))
                .andExpect(jsonPath("$.words[0].translations[0].type").value("n"))
                .andExpect(jsonPath("$.words[0].phrases.length()").value(0));

        verify(wordSelectionService).selectRandomWords(
                VocabularyTypeEnum.JUNIOR_HIGH,
                5
        );
    }

    private List<WordEntry> createWordEntries() {
        WordEntry wordEntry = new WordEntry();
        wordEntry.setWord("ability");

        Translation translation = new Translation();
        translation.setTranslation("能力；才能");
        translation.setType("n");
        wordEntry.setTranslations(List.of(translation));

        return List.of(wordEntry, wordEntry, wordEntry, wordEntry, wordEntry);
    }
}
