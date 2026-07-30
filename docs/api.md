# 接口文档

服务地址：`http://localhost:8080`

请求和响应均使用 JSON，请求头为：

```http
Content-Type: application/json
```

## 接口列表

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/v1/vocabulary-types` | 获取词库列表 |
| POST | `/api/v1/word-batches` | 随机抽取 5 个单词 |
| POST | `/api/v1/quiz-sessions` | 创建测试会话 |
| GET | `/api/v1/quiz-sessions/{quizSessionId}/questions/current` | 获取当前题目 |
| POST | `/api/v1/quiz-sessions/{quizSessionId}/questions/{questionNumber}/answer` | 提交答案 |
| GET | `/api/v1/quiz-sessions/{quizSessionId}/result` | 获取测试结果 |

## 1. 获取词库列表

```http
GET /api/v1/vocabulary-types
```

响应状态：`200 OK`

```json
[
  {
    "type": "SAMPLE",
    "displayName": "示例"
  },
  {
    "type": "JUNIOR_HIGH",
    "displayName": "初中"
  }
]
```

词库类型包括：`SAMPLE`、`JUNIOR_HIGH`、`SENIOR_HIGH`、`CET4`、`CET6`。

## 2. 随机抽取单词

```http
POST /api/v1/word-batches
```

请求：

```json
{
  "vocabularyType": "CET4"
}
```

响应状态：`201 Created`

```json
{
  "wordBatchId": "e58a5b22-cc42-46f4-a846-e3a678945336",
  "vocabularyType": "CET4",
  "totalCount": 5,
  "words": [
    {
      "word": "ability",
      "translations": [
        {
          "translation": "能力",
          "type": "n."
        }
      ],
      "phrases": [
        {
          "phrase": "to the best of one's ability",
          "translation": "尽某人最大努力"
        }
      ]
    }
  ]
}
```

`words` 实际包含 5 个单词。`vocabularyType` 为空或类型不存在时返回 `400 Bad Request`。

## 3. 创建测试会话

```http
POST /api/v1/quiz-sessions
```

请求：

```json
{
  "wordBatchId": "e58a5b22-cc42-46f4-a846-e3a678945336"
}
```

响应状态：`201 Created`

```json
{
  "quizSessionId": "694d6628-e079-451b-8ea8-2fcb45313aaa",
  "totalCount": 5
}
```

单词批次不存在时返回 `404 Not Found`。

## 4. 获取当前题目

```http
GET /api/v1/quiz-sessions/{quizSessionId}/questions/current
```

响应状态：`200 OK`

```json
{
  "questionNumber": 1,
  "totalCount": 5,
  "translations": [
    {
      "translation": "能力",
      "type": "n."
    }
  ]
}
```

测试会话不存在或已经答完时返回 `404 Not Found`。

## 5. 提交答案

```http
POST /api/v1/quiz-sessions/{quizSessionId}/questions/{questionNumber}/answer
```

请求：

```json
{
  "answer": "ability"
}
```

响应状态：`200 OK`

```json
{
  "questionNumber": 1,
  "correct": true,
  "completed": false,
  "word": {
    "word": "ability",
    "translations": [
      {
        "translation": "能力",
        "type": "n."
      }
    ],
    "phrases": []
  }
}
```

- `correct` 表示本题是否正确。
- `completed` 表示 5 道题是否已经全部完成。
- 答案会忽略首尾空格，但区分大小写。
- 会话不存在或提交的题号不是当前题号时返回 `404 Not Found`。

## 6. 获取测试结果

```http
GET /api/v1/quiz-sessions/{quizSessionId}/result
```

响应状态：`200 OK`

```json
{
  "passedCount": 4,
  "totalCount": 5
}
```

测试未完成或会话不存在时返回 `404 Not Found`。

## 调用顺序

1. 获取词库列表。
2. 选择词库并抽取 5 个单词。
3. 使用 `wordBatchId` 创建测试会话。
4. 获取当前题目并提交答案，重复 5 次。
5. 使用 `quizSessionId` 获取最终结果。

单词批次和测试会话保存在服务端内存中，服务重启后原编号失效。
