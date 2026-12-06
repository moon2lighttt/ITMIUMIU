package com.mishka.controller;

import com.mishka.model.StatisticsSnapshot;
import com.mishka.service.RecordService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Controller
public class StatisticsController
{
    private final RecordService recordService;

    public StatisticsController(RecordService recordService)
    {
        this.recordService = recordService;
    }

    @GetMapping("/statistics")
    public String statistics(Model model)
    {
        StatisticsSnapshot statistics = recordService.getStatistics();

        // Форматирование времени последней очистки всей истории запросов
        String lastClearDate;
        if (statistics.lastClearTime() == 0)
        {
            lastClearDate = "Ещё не очищалось...";
        }
        else
        {
            lastClearDate =  Instant.ofEpochMilli(statistics.lastClearTime()).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
        }

        model.addAttribute("statistics", statistics);
        model.addAttribute("lastClearDate", lastClearDate);

        return "statistics";
    }

    @PostMapping("/statistics/clear")
    public String clear()
    {
        recordService.clearRecords();
        return "redirect:/statistics";
    }
}
