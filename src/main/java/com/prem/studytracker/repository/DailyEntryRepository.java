package com.prem.studytracker.repository;

import com.prem.studytracker.entity.DailyEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyEntryRepository extends JpaRepository<DailyEntry, Long> {

    // Find by date
    Optional<DailyEntry> findByEntryDate(LocalDate date);

    // Find entries in a week
    List<DailyEntry> findByWeekIdOrderByEntryDateDesc(Long weekId);

    // Find entries in a date range
    List<DailyEntry> findByEntryDateBetweenOrderByEntryDate(LocalDate start, LocalDate end);

    // Find entries by month for calendar view
    @Query("SELECT d FROM DailyEntry d WHERE YEAR(d.entryDate) = :year AND MONTH(d.entryDate) = :month ORDER BY d.entryDate")
    List<DailyEntry> findByYearAndMonth(@Param("year") int year, @Param("month") int month);

    // Total hours this week
    @Query("SELECT COALESCE(SUM(d.hoursSpent), 0) FROM DailyEntry d WHERE d.week.id = :weekId")
    Double sumHoursByWeek(@Param("weekId") Long weekId);

    // Total hours all time
    @Query("SELECT COALESCE(SUM(d.hoursSpent), 0) FROM DailyEntry d")
    Double sumTotalHours();

    // Count completed entries
    @Query("SELECT COUNT(d) FROM DailyEntry d WHERE d.status = 'COMPLETED'")
    Long countCompletedEntries();

    // All entries ordered by date desc (for history view)
    List<DailyEntry> findAllByOrderByEntryDateDesc();

    // Streak: all dates studied
    @Query("SELECT d.entryDate FROM DailyEntry d WHERE d.status = 'COMPLETED' ORDER BY d.entryDate DESC")
    List<LocalDate> findAllCompletedDates();

    // Recent entries for dashboard
    List<DailyEntry> findTop7ByOrderByEntryDateDesc();
}
