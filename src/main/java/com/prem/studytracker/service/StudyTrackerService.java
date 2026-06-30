package com.prem.studytracker.service;

import com.prem.studytracker.entity.*;
import com.prem.studytracker.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudyTrackerService {

    private final DailyEntryRepository dailyEntryRepo;
    private final StudyWeekRepository weekRepo;
    private final StudyPhaseRepository phaseRepo;
    private final TaskItemRepository taskRepo;
    private final ResourceItemRepository resourceRepo;

    // ── Daily Entry CRUD ─────────────────────────────────────────

    @Transactional
    public DailyEntry saveEntry(DailyEntry entry) {
        // Link tasks and resources back to the entry
        if (entry.getTasks() != null) {
            entry.getTasks().forEach(t -> t.setDailyEntry(entry));
        }
        if (entry.getResources() != null) {
            entry.getResources().forEach(r -> r.setDailyEntry(entry));
        }
        return dailyEntryRepo.save(entry);
    }

    public Optional<DailyEntry> findById(Long id) {
        return dailyEntryRepo.findById(id);
    }

    public Optional<DailyEntry> findByDate(LocalDate date) {
        return dailyEntryRepo.findByEntryDate(date);
    }

    public List<DailyEntry> findAll() {
        return dailyEntryRepo.findAllByOrderByEntryDateDesc();
    }

    public List<DailyEntry> findRecentEntries() {
        return dailyEntryRepo.findTop7ByOrderByEntryDateDesc();
    }

    @Transactional
    public void deleteEntry(Long id) {
        dailyEntryRepo.deleteById(id);
    }

    @Transactional
    public void toggleTaskComplete(Long taskId) {
        taskRepo.findById(taskId).ifPresent(task -> {
            task.setCompleted(!task.getCompleted());
            taskRepo.save(task);
        });
    }

    // ── Phases & Weeks ───────────────────────────────────────────

    public List<StudyPhase> findAllPhases() {
        return phaseRepo.findAll();
    }

    public List<StudyWeek> findAllWeeks() {
        return weekRepo.findAllByOrderByWeekNumber();
    }

    public List<StudyWeek> findWeeksByPhase(Long phaseId) {
        return weekRepo.findByPhaseIdOrderByWeekNumber(phaseId);
    }

    // ── Dashboard Stats ──────────────────────────────────────────

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // Total hours
        Double totalHours = dailyEntryRepo.sumTotalHours();
        stats.put("totalHours", totalHours != null ? String.format("%.1f", totalHours) : "0.0");

        // Total days studied
        long totalDays = dailyEntryRepo.countCompletedEntries();
        stats.put("totalDays", totalDays);

        // Current streak
        stats.put("currentStreak", calculateStreak());

        // Overall progress (out of 63 planned days)
        double progress = Math.min(100.0, (totalDays / 63.0) * 100);
        stats.put("progressPercent", String.format("%.0f", progress));

        // Avg hours/day
        if (totalDays > 0 && totalHours != null) {
            stats.put("avgHoursPerDay", String.format("%.1f", totalHours / totalDays));
        } else {
            stats.put("avgHoursPerDay", "0.0");
        }

        // Recent entries
        stats.put("recentEntries", findRecentEntries());

        // Current week
        stats.put("currentWeek", getCurrentWeekNumber());

        return stats;
    }

    // ── Calendar Data ────────────────────────────────────────────

    public Map<LocalDate, DailyEntry.EntryStatus> getCalendarData(int year, int month) {
        List<DailyEntry> entries = dailyEntryRepo.findByYearAndMonth(year, month);
        Map<LocalDate, DailyEntry.EntryStatus> calendarMap = new LinkedHashMap<>();
        entries.forEach(e -> calendarMap.put(e.getEntryDate(), e.getStatus()));
        return calendarMap;
    }

    // ── Weekly Summary ───────────────────────────────────────────

    public Map<String, Object> getWeeklySummary(Long weekId) {
        Map<String, Object> summary = new LinkedHashMap<>();
        Optional<StudyWeek> week = weekRepo.findById(weekId);
        week.ifPresent(w -> {
            summary.put("week", w);
            summary.put("entries", dailyEntryRepo.findByWeekIdOrderByEntryDateDesc(weekId));
            Double hours = dailyEntryRepo.sumHoursByWeek(weekId);
            summary.put("totalHours", hours != null ? String.format("%.1f", hours) : "0.0");
        });
        return summary;
    }

    // ── Progress by Phase ────────────────────────────────────────

    public List<Map<String, Object>> getPhaseProgress() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<StudyPhase> phases = phaseRepo.findAll();
        for (StudyPhase phase : phases) {
            Map<String, Object> phaseData = new LinkedHashMap<>();
            phaseData.put("phase", phase);
            List<StudyWeek> weeks = weekRepo.findByPhaseIdOrderByWeekNumber(phase.getId());
            phaseData.put("weeks", weeks);
            double totalHrs = 0;
            int completedDays = 0;
            for (StudyWeek week : weeks) {
                Double h = dailyEntryRepo.sumHoursByWeek(week.getId());
                totalHrs += (h != null ? h : 0);
                completedDays += dailyEntryRepo.findByWeekIdOrderByEntryDateDesc(week.getId())
                        .stream().filter(e -> e.getStatus() == DailyEntry.EntryStatus.COMPLETED).count();
            }
            phaseData.put("totalHours", String.format("%.1f", totalHrs));
            phaseData.put("completedDays", completedDays);
            result.add(phaseData);
        }
        return result;
    }

    // ── Helpers ──────────────────────────────────────────────────

    private int calculateStreak() {
        List<LocalDate> dates = dailyEntryRepo.findAllCompletedDates();
        if (dates.isEmpty()) return 0;
        int streak = 0;
        LocalDate expected = LocalDate.now();
        for (LocalDate date : dates) {
            if (date.equals(expected) || date.equals(expected.minusDays(1))) {
                streak++;
                expected = date.minusDays(1);
            } else {
                break;
            }
        }
        return streak;
    }

    private int getCurrentWeekNumber() {
        List<DailyEntry> all = dailyEntryRepo.findAllByOrderByEntryDateDesc();
        if (all.isEmpty()) return 1;
        DailyEntry latest = all.get(0);
        if (latest.getWeek() != null) return latest.getWeek().getWeekNumber();
        return 1;
    }

    // ── Data Initialiser (seeds phases/weeks on first run) ───────

    @Transactional
    public void initializePlanData() {
        if (phaseRepo.count() > 0) return; // already seeded

        // Phase 1
        StudyPhase phase1 = new StudyPhase();
        phase1.setPhaseNumber(1);
        phase1.setTitle("Phase 1: Python & ML Foundations");
        phase1.setSubtitle("Data Science + ML + DL + NLP Bootcamp (Krish Naik)");
        phase1.setGoal("Get Python-fluent for data and understand core ML/DL/NLP before touching GenAI");
        phase1.setTotalWeeks(3);
        phaseRepo.save(phase1);

        String[][] phase1Weeks = {
            {"Python for Data Science", "NumPy, Pandas, Matplotlib, Statistics"},
            {"Core Machine Learning", "Linear/Logistic Regression, Trees, XGBoost, Pipelines"},
            {"Deep Learning & NLP", "Neural Nets, CNNs, RNNs, Transformers, HuggingFace"}
        };
        for (int i = 0; i < phase1Weeks.length; i++) {
            StudyWeek w = new StudyWeek();
            w.setWeekNumber(i + 1);
            w.setTitle(phase1Weeks[i][0]);
            w.setPhase(phase1);
            weekRepo.save(w);
        }

        // Phase 2
        StudyPhase phase2 = new StudyPhase();
        phase2.setPhaseNumber(2);
        phase2.setTitle("Phase 2: Generative AI with LangChain & HuggingFace");
        phase2.setSubtitle("Complete GenAI Course (Krish Naik)");
        phase2.setGoal("Build real GenAI applications using LangChain, HuggingFace, RAG, Agents, and AWS Bedrock");
        phase2.setTotalWeeks(6);
        phaseRepo.save(phase2);

        String[][] phase2Weeks = {
            {"LLM Basics + Prompt Engineering", "LangChain fundamentals, chains, prompts, output parsers"},
            {"Vector Databases + RAG", "Embeddings, FAISS, ChromaDB, RAG pipeline"},
            {"HuggingFace + Open Source LLMs", "Transformers, pipelines, fine-tuning with LoRA"},
            {"LangChain Advanced + Agents", "Agents, ReAct, memory, LangGraph"},
            {"AWS + MLOps for GenAI", "AWS Bedrock, SageMaker, Docker, CI/CD for ML"},
            {"Capstone + Portfolio Polish", "Full-stack GenAI app, GitHub polish, job applications"}
        };
        for (int i = 0; i < phase2Weeks.length; i++) {
            StudyWeek w = new StudyWeek();
            w.setWeekNumber(i + 4); // weeks 4-9
            w.setTitle(phase2Weeks[i][0]);
            w.setPhase(phase2);
            weekRepo.save(w);
        }
    }
}
