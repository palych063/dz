package ru.otus.cache;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Реализация кэша для файлов
 * Хранит содержимое текстовых файлов в памяти
 */
public class FileCache extends AbstractCache<String, String> {

    // Директория, из которой загружаются файлы
    private final String cacheDirectory;

    /**
     * Конструктор файлового кэша
     * @param cacheDirectory директория с файлами
     * @param referenceType тип ссылок для хранения
     */
    public FileCache(String cacheDirectory, ReferenceType referenceType) {
        super(referenceType);
        this.cacheDirectory = cacheDirectory;

        // Проверяем, что директория существует
        Path dirPath = Paths.get(cacheDirectory);
        if (!Files.exists(dirPath)) {
            throw new IllegalArgumentException("Директория не существует: " + cacheDirectory);
        }
        if (!Files.isDirectory(dirPath)) {
            throw new IllegalArgumentException("Указанный путь не является директорией: " + cacheDirectory);
        }
    }

    /**
     * Загрузка содержимого файла по имени
     * @param fileName имя файла
     * @return содержимое файла как строка
     */
    @Override
    protected String load(String fileName) {
        try {
            // Формируем полный путь к файлу
            Path filePath = Paths.get(cacheDirectory, fileName);

            // Проверяем, что файл существует
            if (!Files.exists(filePath)) {
                System.out.println("Файл не найден: " + filePath.toString());
                return null;
            }

            // Читаем содержимое файла
            return Files.readString(filePath);

        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла " + fileName + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Получить директорию кэша
     * @return путь к директории с файлами
     */
    public String getCacheDirectory() {
        return cacheDirectory;
    }
}