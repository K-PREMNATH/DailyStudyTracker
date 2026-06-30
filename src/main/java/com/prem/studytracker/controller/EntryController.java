package com.prem.studytracker.controller;

import com.prem.studytracker.entity.*;
import com.prem.studytracker.service.StudyTrackerService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

@Controller
@RequestMapping("/entry")
@RequiredArgsConstructor
public class EntryController {

    private final StudyTrackerService service;

    // ── List all entries ─────────────────────────────────────────
    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("entries", service.findAll());
        model.addAttribute("activePage", "entries");
        return "entry/list";
    }

    // ── New entry form ───────────────────────────────────────────
    @GetMapping("/new")
    public String newForm(Model model,
                          @RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailyEntry entry = new DailyEntry();
        entry.setEntryDate(date != null ? date : LocalDate.now());
        entry.setTasks(new ArrayList<>());
        entry.setResources(new ArrayList<>());
        populateFormModel(model);
        model.addAttribute("entry", entry);
        model.addAttribute("activePage", "entries");
        model.addAttribute("pageTitle", "Log Today's Study");
        return "entry/form";
    }

    // ── Edit entry ───────────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<DailyEntry> entry = service.findById(id);
        if (entry.isEmpty()) {
            ra.addFlashAttribute("error", "Entry not found.");
            return "redirect:/entry/list";
        }
        // Ensure lists are not null
        DailyEntry e = entry.get();
        if (e.getTasks() == null) e.setTasks(new ArrayList<>());
        if (e.getResources() == null) e.setResources(new ArrayList<>());
        populateFormModel(model);
        model.addAttribute("entry", e);
        model.addAttribute("activePage", "entries");
        model.addAttribute("pageTitle", "Edit Entry – " + e.getEntryDate());
        return "entry/form";
    }

    // ── View entry detail ────────────────────────────────────────
    @GetMapping("/view/{id}")
    public String viewEntry(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<DailyEntry> entry = service.findById(id);
        if (entry.isEmpty()) {
            ra.addFlashAttribute("error", "Entry not found.");
            return "redirect:/entry/list";
        }
        model.addAttribute("entry", entry.get());
        model.addAttribute("activePage", "entries");
        return "entry/view";
    }

    // ── Save entry ───────────────────────────────────────────────
    @PostMapping("/save")
    public String save(@ModelAttribute DailyEntry entry, RedirectAttributes ra) {
        try {
            // Remove nulls from dynamic lists
            if (entry.getTasks() != null) {
                entry.getTasks().removeIf(t -> t.getDescription() == null || t.getDescription().isBlank());
            }
            if (entry.getResources() != null) {
                entry.getResources().removeIf(r -> r.getTitle() == null || r.getTitle().isBlank());
            }
            service.saveEntry(entry);
            ra.addFlashAttribute("success", "Entry saved successfully! Keep going, Prem! 💪");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Failed to save entry: " + ex.getMessage());
        }
        return "redirect:/";
    }

    // ── Delete entry ─────────────────────────────────────────────
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.deleteEntry(id);
        ra.addFlashAttribute("success", "Entry deleted.");
        return "redirect:/entry/list";
    }

    // ── Toggle task complete (AJAX-friendly redirect) ─────────────
    @PostMapping("/task/toggle/{taskId}")
    public String toggleTask(@PathVariable Long taskId,
                             @RequestParam Long entryId,
                             RedirectAttributes ra) {
        service.toggleTaskComplete(taskId);
        return "redirect:/entry/view/" + entryId;
    }

    // ── Helper ───────────────────────────────────────────────────
    private void populateFormModel(Model model) {
        model.addAttribute("weeks", service.findAllWeeks());
        model.addAttribute("statuses", DailyEntry.EntryStatus.values());
        model.addAttribute("priorities", TaskItem.Priority.values());
        model.addAttribute("resourceTypes", ResourceItem.ResourceType.values());
        model.addAttribute("moodLabels", new String[]{"", "Struggling 😔", "Tired 😴", "Neutral 😐", "Good 😊", "Excellent 🔥"});
        model.addAttribute("energyLabels", new String[]{"", "Very Low 🪫", "Low 😪", "Moderate ⚡", "High 💪", "Peak 🚀"});
    }
}
