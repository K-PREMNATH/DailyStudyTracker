package com.prem.studytracker.controller;

import com.prem.studytracker.service.StudyTrackerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequiredArgsConstructor
public class ProgressController {

    private final StudyTrackerService service;

    // ── Phase Progress ───────────────────────────────────────────
    @GetMapping("/progress")
    public String progress(Model model) {
        model.addAttribute("phaseProgress", service.getPhaseProgress());
        model.addAttribute("activePage", "progress");
        return "progress";
    }

    // ── Weekly Summary ───────────────────────────────────────────
    @GetMapping("/weekly/{weekId}")
    public String weeklySummary(@PathVariable Long weekId, Model model) {
        model.addAllAttributes(service.getWeeklySummary(weekId));
        model.addAttribute("allWeeks", service.findAllWeeks());
        model.addAttribute("activePage", "progress");
        return "weekly";
    }

    // ── Calendar View ────────────────────────────────────────────
    @GetMapping("/calendar")
    public String calendar(@RequestParam(required = false) Integer year,
                           @RequestParam(required = false) Integer month,
                           Model model) {
        LocalDate now = LocalDate.now();
        int y = (year != null) ? year : now.getYear();
        int m = (month != null) ? month : now.getMonthValue();

        YearMonth ym = YearMonth.of(y, m);
        model.addAttribute("calendarData", service.getCalendarData(y, m));
        model.addAttribute("yearMonth", ym);
        model.addAttribute("firstDayOfWeek", ym.atDay(1).getDayOfWeek().getValue()); // 1=Mon
        model.addAttribute("daysInMonth", ym.lengthOfMonth());
        model.addAttribute("today", now);
        model.addAttribute("prevMonth", ym.minusMonths(1));
        model.addAttribute("nextMonth", ym.plusMonths(1));
        model.addAttribute("activePage", "calendar");
        return "calendar";
    }
}
