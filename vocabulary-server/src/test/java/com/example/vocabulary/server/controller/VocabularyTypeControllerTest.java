package com.example.vocabulary.server.controller;

import com.example.vocabulary.server.service.impl.VocabularyTypeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link VocabularyTypeController} 的单元测试。
 *
 * @author my
 * @date 2026/07/30
 */
class VocabularyTypeControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        VocabularyTypeController vocabularyTypeController =
                new VocabularyTypeController(new VocabularyTypeServiceImpl());
        mockMvc = MockMvcBuilders.standaloneSetup(vocabularyTypeController).build();
    }

    @Test
    void shouldReturnSupportedVocabularyTypes() throws Exception {
        mockMvc.perform(get("/api/v1/vocabulary-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].type").value("SAMPLE"))
                .andExpect(jsonPath("$[0].displayName").value("示例"))
                .andExpect(jsonPath("$[1].type").value("JUNIOR_HIGH"))
                .andExpect(jsonPath("$[1].displayName").value("初中"))
                .andExpect(jsonPath("$[2].type").value("SENIOR_HIGH"))
                .andExpect(jsonPath("$[3].type").value("CET4"))
                .andExpect(jsonPath("$[4].type").value("CET6"));
    }
}
