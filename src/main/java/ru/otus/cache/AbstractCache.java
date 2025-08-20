package ru.otus.cache;

import java.lang.ref.Reference;
import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Абстрактный класс кэша с поддержкой SoftReference и WeakReference
 * @param <K> тип ключа
 * @param <V> тип значения
 */
public abstract class AbstractCache<K, V> {

    // Используем ConcurrentHashMap для потокобезопасности
    protected final Map<K, Reference<V>> cache = new ConcurrentHashMap<>();

    // Тип ссылки для кэша
    public final ReferenceType referenceType;

    // Типы ссылок, которые можно использовать
    public enum ReferenceType {
        SOFT,   // SoftReference - объекты удаляются при нехватке памяти
        WEAK    // WeakReference - объекты удаляются при следующей сборке мусора
    }

    /**
     * Конструктор кэша
     * @param referenceType тип ссылок для хранения объектов
     */
    public AbstractCache(ReferenceType referenceType) {
        this.referenceType = referenceType;
    }

    /**
     * Получить значение из кэша по ключу
     * @param key ключ для поиска значения
     * @return значение из кэша или null, если значение отсутствует
     */
    public V get(K key) {
        Reference<V> ref = cache.get(key);

        // Если ссылка существует
        if (ref != null) {
            V value = ref.get();

            // Если объект еще не удален сборщиком мусора
            if (value != null) {
                return value;
            } else {
                // Если объект удален, удаляем запись из кэша
                cache.remove(key);
            }
        }

        // Если значения нет в кэше, загружаем его
        return loadAndCache(key);
    }

    /**
     * Загрузить значение по ключу и сохранить в кэш
     * @param key ключ для загрузки значения
     * @return загруженное значение
     */
    private V loadAndCache(K key) {
        V value = load(key);

        if (value != null) {
            // Создаем ссылку в зависимости от типа
            Reference<V> ref;
            if (referenceType == ReferenceType.SOFT) {
                ref = new SoftReference<>(value);
            } else {
                ref = new WeakReference<>(value);
            }

            // Сохраняем ссылку в кэш
            cache.put(key, ref);
        }

        return value;
    }

    /**
     * Абстрактный метод для загрузки значения по ключу
     * Должен быть реализован в конкретных классах
     * @param key ключ для загрузки значения
     * @return загруженное значение
     */
    protected abstract V load(K key);

    /**
     * Добавить значение в кэш напрямую
     * @param key ключ
     * @param value значение
     */
    public void put(K key, V value) {
        Reference<V> ref;
        if (referenceType == ReferenceType.SOFT) {
            ref = new SoftReference<>(value);
        } else {
            ref = new WeakReference<>(value);
        }
        cache.put(key, ref);
    }

    /**
     * Удалить значение из кэша
     * @param key ключ для удаления
     */
    public void remove(K key) {
        cache.remove(key);
    }

    /**
     * Очистить весь кэш
     */
    public void clear() {
        cache.clear();
    }

    /**
     * Получить размер кэша
     * @return количество элементов в кэше
     */
    public int size() {
        return cache.size();
    }
}