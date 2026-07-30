package com.example.vocabulary.data.loader;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

/**
 * 从 classpath 加载 JSON 词库。
 *
 * @author my
 * @date 2026/07/29
 */
public class JsonVocabularyLoader {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 从 classpath 资源读取单词记录。
     *
     * @param vocabularyType 词库类型，不能为 null
     * @return 从 JSON 数组读取的单词记录
     * @throws NullPointerException vocabularyType 为 null 时抛出
     * @throws FileNotFoundException 找不到指定资源时抛出
     * @throws IOException 关闭资源输入流失败时抛出
     * @throws JacksonException JSON 内容无法解析时抛出
     */
    public List<WordEntry> load(VocabularyTypeEnum vocabularyType) throws IOException {
        Objects.requireNonNull(vocabularyType, "vocabularyType must not be null");

        String resourcePath = vocabularyType.getResourcePath();
        ClassLoader classLoader = JsonVocabularyLoader.class.getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new FileNotFoundException("Classpath resource not found: " + resourcePath);
        }

        try (inputStream) {
            return OBJECT_MAPPER.readValue(inputStream, new TypeReference<List<WordEntry>>() {
            });
        }
    }
}
