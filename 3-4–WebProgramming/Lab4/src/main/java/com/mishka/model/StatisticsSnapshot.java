package com.mishka.model;

/**
 * Объект статистики, содержащий все данные на текущий момент
 * @param totalCount общее количество запросов от пользователей
 * @param hitCount общее количество попаданий пользователей
 * @param missCount общее количество промахов пользователей
 * @param lastClearTime последнее время очистки всей истории запросов
 */
public record StatisticsSnapshot (
        int totalCount,
        long hitCount,
        long missCount,
        long lastClearTime
) {}
