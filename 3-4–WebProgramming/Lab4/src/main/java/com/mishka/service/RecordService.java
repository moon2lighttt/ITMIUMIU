package com.mishka.service;

import com.mishka.model.ResultRecord;
import com.mishka.model.StatisticsSnapshot;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class RecordService
{
    /**
     * Массив всех записей
     */
    private final List<ResultRecord> records = new CopyOnWriteArrayList<>();
    private long lastClearTime = 0;

    /**
     * Метод добавления объекта записи в массив записей
     * @param record объект ResultRecord
     */
    private synchronized void addRecord(ResultRecord record)
    {
        records.add(record);
    }

    /**
     * Метод получения текущей статистики для первой страницы
     * @return объект "слепка" текущей статистики
     */
    public synchronized StatisticsSnapshot getStatistics()
    {
        List<ResultRecord> snapshot = List.copyOf(records);
        long hitCount = snapshot.stream()
                .filter(ResultRecord::isHit)
                .count();
        long missCount = snapshot.size() - hitCount;

        return new StatisticsSnapshot(snapshot.size(), hitCount, missCount, lastClearTime);
    }

    /**
     * Метод получения записей только для конкретного пользователя
     * @param sessionId ID сессии конкретного пользователя
     * @return массив записей одного пользователя
     */
    public List<ResultRecord> getRecordsBySession(String sessionId)
    {
        return records.stream()
                .filter(record -> record.sessionId().equals(sessionId))
                .toList();
    }

    /**
     * Метод очистки всех записей
     */
    public synchronized void clearRecords()
    {
        records.clear();
        lastClearTime = System.currentTimeMillis();
    }

    /**
     * Метод для очистки истории запросов конкретного пользователя
     * @param sessionId ID сессии конкретного пользователя
     */
    public synchronized void clearRecordsBySession(String sessionId)
    {
        records.removeIf(record -> record.sessionId().equals(sessionId));
    }

    /**
     * Метод валидации отправленных параметров
     * @param x координата X
     * @param y координата Y
     * @param r параметр R
     */
    private void validateInput(double x, double y, int r)
    {
        if (!Double.isFinite(x) || !(x >= -3 && x <= 5) || !Double.isFinite(y) || y < -5 || y > 3)
        {
            throw new IllegalArgumentException("Недопустимые значения координат точки!");
        }
        if (r < 1 || r > 5)
        {
            throw new IllegalArgumentException("Недопустимое значение параметра R!");
        }
    }

    /**
     * Метод, позволяющий получить полную модель записи отправленной точки
     * @param x координата X
     * @param y координата Y
     * @param r параметр R
     * @param sessionId ID сессии конкретного пользователя
     * @return валидный объект ResultRecord
     */
    public ResultRecord processPoint(double x, double y, int r, String sessionId)
    {
        validateInput(x, y, r);

        long currentTime = System.currentTimeMillis();
        long startTime = System.nanoTime();

        boolean isHit = checkHit(x, y, r);

        double executionTime = (System.nanoTime() - startTime) / 1_000_000.0;

        ResultRecord record = new ResultRecord(x, y, r, isHit, currentTime, executionTime, sessionId);

        addRecord(record);
        return record;
    }

    /**
     * Метод проверки попадания по заданной области
     * @param x координата X
     * @param y координата Y
     * @param r параметр R
     * @return true в случае попадания, иначе - false
     */
    private boolean checkHit(double x, double y, int r)
    {
        boolean rectangle = x >= 0 && y >= 0 && x <= r && y <= (double) r;
        boolean circle = x <= 0 && y >= 0 && x * x + y * y <= (double) (r * r) / 4;
        boolean triangle = x >= 0 && y <= 0 && y >= 2 * x - r;

        return rectangle || circle || triangle;
    }
}
