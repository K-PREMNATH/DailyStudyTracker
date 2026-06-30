package com.prem.studytracker.repository;

import com.prem.studytracker.entity.StudyWeek;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudyWeekRepository extends JpaRepository<StudyWeek, Long> {
    List<StudyWeek> findByPhaseIdOrderByWeekNumber(Long phaseId);
    List<StudyWeek> findAllByOrderByWeekNumber();
}
