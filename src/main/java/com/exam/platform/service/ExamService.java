package com.exam.platform.service;

import com.exam.platform.dto.ExamRequest;
import com.exam.platform.exception.ResourceNotFoundException;
import com.exam.platform.exception.UnauthorizedException;
import com.exam.platform.model.Exam;
import com.exam.platform.model.User;
import com.exam.platform.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ExamService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private UserService userService;

    public Exam createExam(ExamRequest request) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new UnauthorizedException("Only admins can create exams");
        }

        Exam exam = new Exam();
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDuration(request.getDuration());
        exam.setTotalMarks(request.getTotalMarks());
        exam.setPassingMarks(request.getPassingMarks());
        exam.setStartDate(request.getStartDate());
        exam.setEndDate(request.getEndDate());
        exam.setMaxAttempts(request.getMaxAttempts() != null ? request.getMaxAttempts() : 1);
        exam.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        exam.setCreatedBy(currentUser.getId());

        return examRepository.save(exam);
    }

    public Exam updateExam(Long id, ExamRequest request) {
        Exam exam = getExamById(id);
        User currentUser = userService.getCurrentUser();
        
        if (currentUser.getRole() != User.Role.ADMIN || !exam.getCreatedBy().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to update this exam");
        }

        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDuration(request.getDuration());
        exam.setTotalMarks(request.getTotalMarks());
        exam.setPassingMarks(request.getPassingMarks());
        exam.setStartDate(request.getStartDate());
        exam.setEndDate(request.getEndDate());
        exam.setMaxAttempts(request.getMaxAttempts());
        exam.setIsActive(request.getIsActive());

        return examRepository.save(exam);
    }

    public void deleteExam(Long id) {
        Exam exam = getExamById(id);
        User currentUser = userService.getCurrentUser();
        
        if (currentUser.getRole() != User.Role.ADMIN || !exam.getCreatedBy().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to delete this exam");
        }

        examRepository.delete(exam);
    }

    public Exam getExamById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
    }

    public List<Exam> getAllExams() {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() == User.Role.ADMIN) {
            return examRepository.findAll();
        }
        return examRepository.findByIsActiveTrue();
    }

    public List<Exam> getAvailableExams() {
        return examRepository.findAvailableExams(LocalDateTime.now());
    }

    public boolean isExamAvailable(Exam exam) {
        LocalDateTime now = LocalDateTime.now();
        if (exam.getStartDate() != null && now.isBefore(exam.getStartDate())) {
            return false;
        }
        if (exam.getEndDate() != null && now.isAfter(exam.getEndDate())) {
            return false;
        }
        return exam.getIsActive();
    }
}
