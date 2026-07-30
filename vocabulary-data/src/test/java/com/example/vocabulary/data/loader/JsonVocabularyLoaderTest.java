package com.example.vocabulary.data.loader;

import com.example.vocabulary.data.model.VocabularyTypeEnum;
import com.example.vocabulary.data.model.WordEntry;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link JsonVocabularyLoader} 的单元测试。
 *
 * @author my
 * @date 2026/07/29
 */
class JsonVocabularyLoaderTest {

    @Test
    void shouldLoadSampleVocabulary() throws IOException {
        JsonVocabularyLoader loader = new JsonVocabularyLoader();

        List<WordEntry> wordEntries = loader.load(VocabularyTypeEnum.SAMPLE);
        WordEntry firstWordEntry = wordEntries.get(0);

        assertAll(
                () -> assertEquals(20, wordEntries.size()),
                () -> assertEquals("ability", firstWordEntry.getWord()),
                () -> assertEquals("能力；才能",
                        firstWordEntry.getTranslations().get(0).getTranslation()),
                () -> assertEquals("n", firstWordEntry.getTranslations().get(0).getType()),
                () -> assertEquals("learning ability",
                        firstWordEntry.getPhrases().get(0).getPhrase())
        );
    }
}
