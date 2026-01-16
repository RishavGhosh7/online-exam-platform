package com.exam.platform.repository;

import com.exam.platform.model.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByIsActiveTrue();
    List<Exam> findByCreatedBy(Long createdBy);
    
    @Query("SELECT e FROM Exam e WHERE e.isActive = true AND " +
           "(e.startDate IS NULL OR e.startDate <= :now) AND " +
           "(e.endDate IS NULL OR e.endDate >= :now)")
    List<Exam> findAvailableExams(LocalDateTime now);
}
