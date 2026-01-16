package com.exam.platform.service;

import com.exam.platform.exception.BadRequestException;
import com.exam.platform.model.Exam;
import com.exam.platform.model.ExamAttempt;
import com.exam.platform.model.User;
import com.exam.platform.repository.ExamAttemptRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class ExamAttemptService {

    @Autowired
    private ExamAttemptRepository examAttemptRepository;

    @Autowired
    private UserService userService;

    public ExamAttempt getOrCreateAttempt(Long examId, Long userId) {
        Optional<ExamAttempt> attemptOpt = examAttemptRepository.findByExamIdAndUserId(examId, userId);
        
        if (attemptOpt.isPresent()) {
            return attemptOpt.get();
        }
        
        ExamAttempt attempt = new ExamAttempt();
        attempt.setExamId(examId);
        attempt.setUserId(userId);
        attempt.setAttemptCount(0);
        return examAttemptRepository.save(attempt);
    }

    public void incrementAttempt(Long examId, Long userId) {
        ExamAttempt attempt = getOrCreateAttempt(examId, userId);
        attempt.setAttemptCount(attempt.getAttemptCount() + 1);
        attempt.setLastAttemptDate(LocalDateTime.now());
        examAttemptRepository.save(attempt);
    }

    public Integer getAttemptCount(Long examId, Long userId) {
        Optional<ExamAttempt> attemptOpt = examAttemptRepository.findByExamIdAndUserId(examId, userId);
        return attemptOpt.map(ExamAttempt::getAttemptCount).orElse(0);
    }

    public boolean canAttempt(Exam exam, User user) {
        Integer currentAttempts = getAttemptCount(exam.getId(), user.getId());
        return currentAttempts < exam.getMaxAttempts();
    }

    public void validateAttempt(Exam exam, User user) {
        if (!canAttempt(exam, user)) {
            throw new BadRequestException("Maximum attempts reached for this exam");
        }
    }
}
