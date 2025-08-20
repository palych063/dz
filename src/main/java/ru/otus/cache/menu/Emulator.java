package ru.otus.cache.menu;


import ru.otus.cache.AbstractCache.ReferenceType;
import ru.otus.cache.FileCache;

import java.util.Scanner;

/**
 * Эмулятор для работы с файловым кэшем
 * Предоставляет интерфейс для взаимодействия с пользователем
 */
public class Emulator {

    // Текущий кэш
    private FileCache fileCache;

    // Сканер для чтения пользовательского ввода
    private final Scanner scanner;

    /**
     * Конструктор эмулятора
     */
    public Emulator() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Запуск эмулятора
     */
    public void run() {
        System.out.println("=== Файловый кэш эмулятор ===");

        while (true) {
            showMenu();
            int choice = getMenuChoice();

            try {
                switch (choice) {
                    case 1 -> setCacheDirectory();
                    case 2 -> loadFileToCache();
                    case 3 -> getFileFromCache();
                    case 4 -> showCacheInfo();
                    case 5 -> clearCache();
                    case 0 -> {
                        System.out.println("Выход из программы...");
                        return;
                    }
                    default -> System.out.println("Неверный выбор. Попробуйте снова.");
                }
            } catch (Exception e) {
                System.err.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
        }
    }

    /**
     * Отображение меню
     */
    private void showMenu() {
        System.out.println("\n--- Меню ---");
        System.out.println("1. Указать кэшируемую директорию");
        System.out.println("2. Загрузить содержимое файла в кэш");
        System.out.println("3. Получить содержимое файла из кэша");
        System.out.println("4. Показать информацию о кэше");
        System.out.println("5. Очистить кэш");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    /**
     * Получение выбора пользователя
     * @return номер выбранного пункта меню
     */
    private int getMenuChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Установка директории для кэширования
     */
    private void setCacheDirectory() {
        System.out.print("Введите путь к директории с файлами: ");
        String directory = scanner.nextLine().trim();

        if (directory.isEmpty()) {
            System.out.println("Путь не может быть пустым.");
            return;
        }

        try {
            // Спрашиваем тип ссылок
            System.out.println("Выберите тип ссылок:");
            System.out.println("1. SoftReference (удаляются при нехватке памяти)");
            System.out.println("2. WeakReference (удаляются при сборке мусора)");
            System.out.print("Ваш выбор (1 или 2): ");

            int refChoice = getMenuChoice();
            ReferenceType referenceType = (refChoice == 2) ? ReferenceType.WEAK : ReferenceType.SOFT;

            // Создаем кэш
            fileCache = new FileCache(directory, referenceType);
            System.out.println("Директория установлена: " + directory);
            System.out.println("Тип ссылок: " + (referenceType == ReferenceType.SOFT ? "SoftReference" : "WeakReference"));

        } catch (Exception e) {
            System.err.println("Ошибка при установке директории: " + e.getMessage());
        }
    }

    /**
     * Загрузка файла в кэш
     */
    private void loadFileToCache() {
        if (fileCache == null) {
            System.out.println("Сначала укажите директорию для кэширования.");
            return;
        }

        System.out.print("Введите имя файла для загрузки: ");
        String fileName = scanner.nextLine().trim();

        if (fileName.isEmpty()) {
            System.out.println("Имя файла не может быть пустым.");
            return;
        }

        // Получаем содержимое файла (это автоматически загрузит его в кэш)
        String content = fileCache.get(fileName);

        if (content != null) {
            System.out.println("Файл успешно загружен в кэш.");
            System.out.println("Размер содержимого: " + content.length() + " символов");
        } else {
            System.out.println("Не удалось загрузить файл в кэш.");
        }
    }

    /**
     * Получение файла из кэша
     */
    private void getFileFromCache() {
        if (fileCache == null) {
            System.out.println("Сначала укажите директорию для кэширования.");
            return;
        }

        System.out.print("Введите имя файла для получения: ");
        String fileName = scanner.nextLine().trim();

        if (fileName.isEmpty()) {
            System.out.println("Имя файла не может быть пустым.");
            return;
        }

        // Получаем содержимое файла из кэша
        String content = fileCache.get(fileName);

        if (content != null) {
            System.out.println("\n=== Содержимое файла " + fileName + " ===");
            System.out.println(content);
            System.out.println("=== Конец файла ===");
        } else {
            System.out.println("Файл не найден или не может быть загружен.");
        }
    }


    /**
     * Отображение информации о кэше
     */
    private void showCacheInfo() {
        if (fileCache == null) {
            System.out.println("Кэш не инициализирован.");
            return;
        }

        System.out.println("=== Информация о кэше ===");
        System.out.println("Директория: " + fileCache.getCacheDirectory());
        System.out.println("Количество элементов в кэше: " + fileCache.size());

        // Показываем тип ссылок
        String refType = fileCache.referenceType == ReferenceType.SOFT ?
                "SoftReference" : "WeakReference";
        System.out.println("Тип ссылок: " + refType);
    }

    /**
     * Очистка кэша
     */
    private void clearCache() {
        if (fileCache == null) {
            System.out.println("Кэш не инициализирован.");
            return;
        }

        fileCache.clear();
        System.out.println("Кэш очищен.");
    }

    /**
     * Точка входа в программу
     */
    public static void main(String[] args) {
        Emulator emulator = new Emulator();
        emulator.run();
    }
}