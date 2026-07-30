"use client";

import { FormEvent, useEffect, useRef, useState } from "react";

type VocabularyType = {
  type: string;
  displayName: string;
};

type Translation = {
  translation: string;
  type: string;
};

type Phrase = {
  phrase: string;
  translation: string;
};

type WordEntry = {
  word: string;
  translations: Translation[];
  phrases: Phrase[];
};

type WordBatch = {
  wordBatchId: string;
  vocabularyType: string;
  totalCount: number;
  words: WordEntry[];
};

type QuizSession = {
  quizSessionId: string;
  totalCount: number;
};

type QuizQuestion = {
  questionNumber: number;
  totalCount: number;
  translations: Translation[];
};

type QuizAnswer = {
  questionNumber: number;
  correct: boolean;
  completed: boolean;
  word: WordEntry;
};

type QuizResult = {
  passedCount: number;
  totalCount: number;
};

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options?.headers,
    },
  });

  if (!response.ok) {
    throw new Error(`请求失败（${response.status}）`);
  }

  return response.json() as Promise<T>;
}

function TranslationList({
  translations,
}: {
  translations: Translation[];
}) {
  return (
    <ul className="translation-list">
      {translations.map((item, index) => (
        <li key={`${item.type}-${item.translation}-${index}`}>
          {item.type && <span className="word-type">{item.type}</span>}
          <span>{item.translation}</span>
        </li>
      ))}
    </ul>
  );
}

function WordDetail({ entry }: { entry: WordEntry }) {
  return (
    <div className="word-detail">
      <h3>{entry.word}</h3>
      <TranslationList translations={entry.translations} />
      {entry.phrases.length > 0 && (
        <div className="phrases">
          <span className="section-label">常用短语</span>
          {entry.phrases.map((phrase, index) => (
            <p key={`${phrase.phrase}-${index}`}>
              <strong>{phrase.phrase}</strong>
              <span>{phrase.translation}</span>
            </p>
          ))}
        </div>
      )}
    </div>
  );
}

export default function Home() {
  const [vocabularyTypes, setVocabularyTypes] = useState<VocabularyType[]>([]);
  const [selectedType, setSelectedType] = useState("");
  const [wordBatch, setWordBatch] = useState<WordBatch | null>(null);
  const [quizSession, setQuizSession] = useState<QuizSession | null>(null);
  const [question, setQuestion] = useState<QuizQuestion | null>(null);
  const [answer, setAnswer] = useState("");
  const [feedback, setFeedback] = useState<QuizAnswer | null>(null);
  const [result, setResult] = useState<QuizResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const answerInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    request<VocabularyType[]>("/api/v1/vocabulary-types")
      .then((types) => {
        setVocabularyTypes(types);
        setSelectedType(types[0]?.type ?? "");
      })
      .catch(() => setError("词库加载失败，请确认后端已在 8080 端口启动。"));
  }, []);

  useEffect(() => {
    if (question && !feedback) {
      answerInputRef.current?.focus();
    }
  }, [question, feedback]);

  async function createWordBatch() {
    if (!selectedType) {
      return;
    }

    setLoading(true);
    setError("");
    try {
      const batch = await request<WordBatch>("/api/v1/word-batches", {
        method: "POST",
        body: JSON.stringify({ vocabularyType: selectedType }),
      });
      setWordBatch(batch);
      setQuizSession(null);
      setQuestion(null);
      setFeedback(null);
      setResult(null);
    } catch {
      setError("抽取单词失败，请稍后重试。");
    } finally {
      setLoading(false);
    }
  }

  async function startQuiz() {
    if (!wordBatch) {
      return;
    }

    setLoading(true);
    setError("");
    try {
      const session = await request<QuizSession>("/api/v1/quiz-sessions", {
        method: "POST",
        body: JSON.stringify({ wordBatchId: wordBatch.wordBatchId }),
      });
      const firstQuestion = await request<QuizQuestion>(
        `/api/v1/quiz-sessions/${session.quizSessionId}/questions/current`,
      );
      setQuizSession(session);
      setQuestion(firstQuestion);
      setFeedback(null);
      setResult(null);
      setAnswer("");
    } catch {
      setError("测试创建失败，请重新抽取单词后再试。");
    } finally {
      setLoading(false);
    }
  }

  async function submitAnswer(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!quizSession || !question) {
      return;
    }

    setLoading(true);
    setError("");
    try {
      const currentFeedback = await request<QuizAnswer>(
        `/api/v1/quiz-sessions/${quizSession.quizSessionId}/questions/${question.questionNumber}/answer`,
        {
          method: "POST",
          body: JSON.stringify({ answer }),
        },
      );
      setFeedback(currentFeedback);
    } catch {
      setError("答案提交失败，请重试。");
    } finally {
      setLoading(false);
    }
  }

  async function continueQuiz() {
    if (!quizSession || !feedback) {
      return;
    }

    setLoading(true);
    setError("");
    try {
      if (feedback.completed) {
        const quizResult = await request<QuizResult>(
          `/api/v1/quiz-sessions/${quizSession.quizSessionId}/result`,
        );
        setResult(quizResult);
        return;
      }

      const nextQuestion = await request<QuizQuestion>(
        `/api/v1/quiz-sessions/${quizSession.quizSessionId}/questions/current`,
      );
      setQuestion(nextQuestion);
      setFeedback(null);
      setAnswer("");
    } catch {
      setError("下一题加载失败，请重试。");
    } finally {
      setLoading(false);
    }
  }

  function resetRound() {
    setWordBatch(null);
    setQuizSession(null);
    setQuestion(null);
    setFeedback(null);
    setResult(null);
    setAnswer("");
    setError("");
  }

  const selectedTypeName =
    vocabularyTypes.find((item) => item.type === selectedType)?.displayName ??
    "";

  return (
    <main className="container">
      <h1>英语单词学习</h1>

      {error && <div className="error-message">{error}</div>}

      <section className="panel" aria-live="polite">
        {!wordBatch && (
          <>
            <label className="field">
              <span>词库</span>
              <select
                value={selectedType}
                onChange={(event) => setSelectedType(event.target.value)}
                disabled={loading || vocabularyTypes.length === 0}
              >
                {vocabularyTypes.map((item) => (
                  <option key={item.type} value={item.type}>
                    {item.displayName}
                  </option>
                ))}
              </select>
            </label>
            <button
              type="button"
              onClick={createWordBatch}
              disabled={loading || !selectedType}
            >
              {loading ? "正在抽取…" : "随机抽取 5 个单词"}
            </button>
          </>
        )}

        {wordBatch && !quizSession && (
          <>
            <h2>{selectedTypeName}词库</h2>

            <div className="word-grid">
              {wordBatch.words.map((entry, index) => (
                <article className="word-card" key={`${entry.word}-${index}`}>
                  <WordDetail entry={entry} />
                </article>
              ))}
            </div>

            <div className="actions">
              <button
                className="secondary"
                type="button"
                onClick={createWordBatch}
                disabled={loading}
              >
                换一组
              </button>
              <button type="button" onClick={startQuiz} disabled={loading}>
                {loading ? "正在准备…" : "开始测试"}
              </button>
            </div>
          </>
        )}

        {quizSession && question && !result && (
          <>
            <p className="progress">
              第 {question.questionNumber} 题 / 共 {question.totalCount} 题
            </p>

            {!feedback ? (
              <>
                <div className="question">
                  <TranslationList translations={question.translations} />
                </div>

                <form className="answer-form" onSubmit={submitAnswer}>
                  <label className="field" htmlFor="answer">
                    <span>单词</span>
                    <input
                      ref={answerInputRef}
                      id="answer"
                      value={answer}
                      onChange={(event) => setAnswer(event.target.value)}
                      placeholder="输入英文单词"
                      autoComplete="off"
                      disabled={loading}
                    />
                  </label>
                  <button
                    type="submit"
                    disabled={loading}
                  >
                    {loading ? "提交中…" : "提交答案"}
                  </button>
                </form>
              </>
            ) : (
              <div className="feedback">
                <p className={feedback.correct ? "correct" : "incorrect"}>
                  {feedback.correct ? "回答正确" : "回答错误"}
                </p>
                <WordDetail entry={feedback.word} />
                <button
                  type="button"
                  onClick={continueQuiz}
                  disabled={loading}
                >
                  {loading
                    ? "加载中…"
                    : feedback.completed
                      ? "查看成绩"
                      : "下一题"}
                </button>
              </div>
            )}
          </>
        )}

        {result && (
          <div className="result">
            <p>
              通过：<strong>{result.passedCount}</strong> / {result.totalCount}
            </p>
            <button type="button" onClick={resetRound}>
              再来一组
            </button>
          </div>
        )}
      </section>
    </main>
  );
}
