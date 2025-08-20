package ru.otus.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для файлового кэша
 */
public class FileCacheTest {

    @TempDir
    Path tempDir;

    private FileCache softCache;
    private FileCache weakCache;

    @BeforeEach
    void setUp() throws IOException {
        // Создаем тестовые файлы
        Path testFile1 = tempDir.resolve("test1.txt");
        Path testFile2 = tempDir.resolve("test2.txt");

        Files.writeString(testFile1, "Содержимое первого файла");
        Files.writeString(testFile2, "Содержимое второго файла");

        // Создаем кэши
        softCache = new FileCache(tempDir.toString(), AbstractCache.ReferenceType.SOFT);
        weakCache = new FileCache(tempDir.toString(), AbstractCache.ReferenceType.WEAK);
    }

    @Test
    @DisplayName("Тест загрузки файла в SoftReference кэш")
    void testSoftCacheLoad() {
        String content = softCache.get("test1.txt");
        assertNotNull(content);
        assertEquals("Содержимое первого файла", content);
    }

    @Test
    @DisplayName("Тест загрузки файла в WeakReference кэш")
    void testWeakCacheLoad() {
        String content = weakCache.get("test2.txt");
        assertNotNull(content);
        assertEquals("Содержимое второго файла", content);
    }

    @Test
    @DisplayName("Тест получения несуществующего файла")
    void testNonExistentFile() {
        String content = softCache.get("nonexistent.txt");
        assertNull(content);
    }

    @Test
    @DisplayName("Тест кэширования")
    void testCaching() {
        // Первый вызов - загрузка из файла
        String content1 = softCache.get("test1.txt");
        assertNotNull(content1);

        // Второй вызов - должно вернуться из кэша
        String content2 = softCache.get("test1.txt");
        assertEquals(content1, content2);
    }

    @Test
    @DisplayName("Тест размера кэша")
    void testCacheSize() {
        assertEquals(0, softCache.size());

        softCache.get("test1.txt");
        assertEquals(1, softCache.size());

        softCache.get("test2.txt");
        assertEquals(2, softCache.size());
    }

    @Test
    @DisplayName("Тест очистки кэша")
    void testCacheClear() {
        softCache.get("test1.txt");
        softCache.get("test2.txt");

        assertEquals(2, softCache.size());

        softCache.clear();
        assertEquals(0, softCache.size());
    }

    @Test
    @DisplayName("Тест добавления в кэш напрямую")
    void testDirectPut() {
        softCache.put("direct_key.txt", "Прямое значение");
        String content = softCache.get("direct_key.txt");
        assertEquals("Прямое значение", content);
    }
}