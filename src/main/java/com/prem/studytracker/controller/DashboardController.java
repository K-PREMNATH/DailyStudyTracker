package com.prem.studytracker.controller;

import com.prem.studytracker.service.StudyTrackerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final StudyTrackerService service;

    @GetMapping("/")
    public String dashboard(Model model) {
        service.initializePlanData(); // seed on first run
        model.addAllAttributes(service.getDashboardStats());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }
}
