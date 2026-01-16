package com.exam.platform.repository;

import com.exam.platform.model.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByUserId(Long userId);
    List<Result> findByExamId(Long examId);
    List<Result> findByUserIdAndExamId(Long userId, Long examId);
    
    @Query("SELECT r FROM Result r JOIN FETCH r.user JOIN FETCH r.exam")
    List<Result> findAllWithUserAndExam();
    
    @Query("SELECT r FROM Result r JOIN FETCH r.user JOIN FETCH r.exam WHERE r.examId = :examId")
    List<Result> findByExamIdWithUserAndExam(Long examId);
}
