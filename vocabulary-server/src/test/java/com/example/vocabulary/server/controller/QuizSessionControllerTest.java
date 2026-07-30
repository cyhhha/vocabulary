package com.example.vocabulary.server.controller;

import com.example.vocabulary.data.model.Translation;
import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import com.example.vocabulary.server.dto.QuizSessionDTO;
import com.example.vocabulary.server.model.WordBatch;
import com.example.vocabulary.server.service.WordBatchService;
import com.example.vocabulary.server.service.impl.QuizSessionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link QuizSessionController} 的单元测试。
 *
 * @author my
 * @date 2026/07/30
 */
class QuizSessionControllerTest {

    private WordBatchService wordBatchService;

    private QuizSessionServiceImpl quizSessionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        wordBatchService = mock(WordBatchService.class);
        quizSessionService = new QuizSessionServiceImpl(wordBatchService);
        QuizSessionController quizSessionController =
                new QuizSessionController(quizSessionService);
        mockMvc = MockMvcBuilders.standaloneSetup(quizSessionController).build();
    }

    @Test
    void shouldCreateQuizSessionFromWordBatch() throws Exception {
        String wordBatchId = "batch-123";
        WordBatch wordBatch = createWordBatch(wordBatchId);
        when(wordBatchService.findWordBatch(wordBatchId))
                .thenReturn(Optional.of(wordBatch));

        mockMvc.perform(post("/api/v1/quiz-sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "wordBatchId": "batch-123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quizSessionId").isNotEmpty())
                .andExpect(jsonPath("$.totalCount").value(5));
    }

    @Test
    void shouldReturnCurrentQuestionWithoutWordAndPhrases() throws Exception {
        String wordBatchId = "batch-123";
        when(wordBatchService.findWordBatch(wordBatchId))
                .thenReturn(Optional.of(createWordBatch(wordBatchId)));
        QuizSessionDTO quizSession =
                quizSessionService.createQuizSession(wordBatchId).orElseThrow();

        mockMvc.perform(get(
                        "/api/v1/quiz-sessions/{quizSessionId}/questions/current",
                        quizSession.getQuizSessionId()
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionNumber").value(1))
                .andExpect(jsonPath("$.totalCount").value(5))
                .andExpect(jsonPath("$.translations[0].translation")
                        .value("能力；才能"))
                .andExpect(jsonPath("$.translations[0].type").value("n"))
                .andExpect(jsonPath("$.word").doesNotExist())
                .andExpect(jsonPath("$.phrases").doesNotExist());
    }

    @Test
    void shouldAcceptTrimmedCaseSensitiveAnswerAndAdvanceQuestion()
            throws Exception {
        QuizSessionDTO quizSession = createQuizSession();

        mockMvc.perform(post(
                        "/api/v1/quiz-sessions/{quizSessionId}/questions/1/answer",
                        quizSession.getQuizSessionId()
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "answer": "  ability  "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionNumber").value(1))
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.word.word").value("ability"))
                .andExpect(jsonPath("$.word.translations[0].translation")
                        .value("能力；才能"));

        mockMvc.perform(get(
                        "/api/v1/quiz-sessions/{quizSessionId}/questions/current",
                        quizSession.getQuizSessionId()
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionNumber").value(2));
    }

    @Test
    void shouldRejectAnswerWithDifferentCase() throws Exception {
        QuizSessionDTO quizSession = createQuizSession();

        mockMvc.perform(post(
                        "/api/v1/quiz-sessions/{quizSessionId}/questions/1/answer",
                        quizSession.getQuizSessionId()
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "answer": "Ability"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false));
    }

    @Test
    void shouldReturnResultOnlyAfterAllQuestionsAreAnswered()
            throws Exception {
        QuizSessionDTO quizSession = createQuizSession();
        String quizSessionId = quizSession.getQuizSessionId();

        mockMvc.perform(get(
                        "/api/v1/quiz-sessions/{quizSessionId}/result",
                        quizSessionId
                ))
                .andExpect(status().isNotFound());

        for (int questionNumber = 1; questionNumber <= 5; questionNumber++) {
            String answer = questionNumber == 3 ? "Ability" : "ability";
            quizSessionService.submitAnswer(
                    quizSessionId,
                    questionNumber,
                    answer
            ).orElseThrow();
        }

        mockMvc.perform(get(
                        "/api/v1/quiz-sessions/{quizSessionId}/result",
                        quizSessionId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passedCount").value(4))
                .andExpect(jsonPath("$.totalCount").value(5));
    }

    @Test
    void shouldReturnNotFoundForUnknownWordBatch() throws Exception {
        when(wordBatchService.findWordBatch("unknown"))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/quiz-sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "wordBatchId": "unknown"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    private QuizSessionDTO createQuizSession() {
        String wordBatchId = "batch-123";
        when(wordBatchService.findWordBatch(wordBatchId))
                .thenReturn(Optional.of(createWordBatch(wordBatchId)));
        return quizSessionService.createQuizSession(wordBatchId).orElseThrow();
    }

    private WordBatch createWordBatch(String wordBatchId) {
        Translation translation = new Translation();
        translation.setTranslation("能力；才能");
        translation.setType("n");

        WordEntry wordEntry = new WordEntry();
        wordEntry.setWord("ability");
        wordEntry.setTranslations(List.of(translation));
        return new WordBatch(
                wordBatchId,
                VocabularyTypeEnum.SAMPLE,
                List.of(wordEntry, wordEntry, wordEntry, wordEntry, wordEntry)
        );
    }
}
