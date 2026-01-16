package com.exam.platform.repository;

import com.exam.platform.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByExamId(Long examId);
    List<Question> findByExamIdAndCategory(Long examId, String category);
    void deleteByExamId(Long examId);
}
