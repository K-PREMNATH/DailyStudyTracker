package com.prem.studytracker.repository;

import com.prem.studytracker.entity.StudyPhase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudyPhaseRepository extends JpaRepository<StudyPhase, Long> {
}
