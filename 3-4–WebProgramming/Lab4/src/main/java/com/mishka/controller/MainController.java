package com.mishka.controller;

import com.mishka.service.RecordService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MainController
{

    private final RecordService recordService;

    public MainController(RecordService recordService)
    {
        this.recordService = recordService;
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model)
    {
        String sessionId = session.getId();
        model.addAttribute("records", recordService.getRecordsBySession(sessionId));

        return "index";
    }

    @PostMapping("/check")
    public String check(@RequestParam("x") double x, @RequestParam("y") double y, @RequestParam("r") int r, HttpSession session)
    {
        recordService.processPoint(x, y, r, session.getId());

        return "redirect:/";
    }

    @PostMapping("/clear")
    public String clear(HttpSession session)
    {
        recordService.clearRecordsBySession(session.getId());
        return "redirect:/";
    }

}
