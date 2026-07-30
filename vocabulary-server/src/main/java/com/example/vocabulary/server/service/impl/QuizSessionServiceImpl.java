package com.example.vocabulary.server.service.impl;

import com.example.vocabulary.data.model.WordEntry;
import com.example.vocabulary.server.dto.QuizAnswerDTO;
import com.example.vocabulary.server.dto.QuizQuestionDTO;
import com.example.vocabulary.server.dto.QuizResultDTO;
import com.example.vocabulary.server.dto.QuizSessionDTO;
import com.example.vocabulary.server.model.QuizSession;
import com.example.vocabulary.server.model.WordBatch;
import com.example.vocabulary.server.service.QuizSessionService;
import com.example.vocabulary.server.service.WordBatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@link QuizSessionService} 的默认实现。
 *
 * @author my
 * @date 2026/07/30
 */
@Service
@RequiredArgsConstructor
public class QuizSessionServiceImpl implements QuizSessionService {

    private final WordBatchService wordBatchService;

    private final Map<String, QuizSession> quizSessionMap =
            new ConcurrentHashMap<>();

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<QuizSessionDTO> createQuizSession(String wordBatchId) {
        Optional<WordBatch> wordBatchOptional =
                wordBatchService.findWordBatch(wordBatchId);
        if (wordBatchOptional.isEmpty()) {
            return Optional.empty();
        }

        WordBatch wordBatch = wordBatchOptional.get();
        String quizSessionId = UUID.randomUUID().toString();
        QuizSession quizSession = new QuizSession(
                quizSessionId,
                wordBatch.getWordBatchId(),
                wordBatch.getWords()
        );
        quizSessionMap.put(quizSessionId, quizSession);
        return Optional.of(new QuizSessionDTO(
                quizSessionId,
                quizSession.getWords().size()
        ));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<QuizQuestionDTO> getCurrentQuestion(
            String quizSessionId
    ) {
        QuizSession quizSession = quizSessionMap.get(quizSessionId);
        if (quizSession == null) {
            return Optional.empty();
        }

        int questionIndex = quizSession.getCurrentQuestionIndex();
        if (questionIndex >= quizSession.getWords().size()) {
            return Optional.empty();
        }

        WordEntry wordEntry = quizSession.getWords().get(questionIndex);
        return Optional.of(new QuizQuestionDTO(
                questionIndex + 1,
                quizSession.getWords().size(),
                wordEntry.getTranslations()
        ));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<QuizAnswerDTO> submitAnswer(
            String quizSessionId,
            int questionNumber,
            String answer
    ) {
        QuizSession quizSession = quizSessionMap.get(quizSessionId);
        if (quizSession == null) {
            return Optional.empty();
        }

        int questionIndex = quizSession.getCurrentQuestionIndex();
        if (questionIndex >= quizSession.getWords().size()
                || questionNumber != questionIndex + 1) {
            return Optional.empty();
        }

        WordEntry wordEntry = quizSession.getWords().get(questionIndex);
        boolean correct = answer.trim().equals(wordEntry.getWord());
        quizSession.recordAnswer(correct);
        boolean completed = quizSession.getCurrentQuestionIndex()
                >= quizSession.getWords().size();
        return Optional.of(new QuizAnswerDTO(
                questionNumber,
                correct,
                completed,
                wordEntry
        ));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<QuizResultDTO> getQuizResult(String quizSessionId) {
        QuizSession quizSession = quizSessionMap.get(quizSessionId);
        if (quizSession == null
                || quizSession.getCurrentQuestionIndex()
                < quizSession.getWords().size()) {
            return Optional.empty();
        }

        return Optional.of(new QuizResultDTO(
                quizSession.getPassedCount(),
                quizSession.getWords().size()
        ));
    }
}
