package com.exam.platform.service;

import com.exam.platform.dto.ExamSubmissionRequest;
import com.exam.platform.exception.BadRequestException;
import com.exam.platform.exception.ResourceNotFoundException;
import com.exam.platform.model.*;
import com.exam.platform.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private ExamService examService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserService userService;

    @Autowired
    private ExamAttemptService examAttemptService;

    public Result submitExam(ExamSubmissionRequest request) {
        User currentUser = userService.getCurrentUser();
        Exam exam = examService.getExamById(request.getExamId());
        
        // Validate attempt
        examAttemptService.validateAttempt(exam, currentUser);
        
        // Get all questions for the exam
        List<Question> questions = questionService.getQuestionsByExamId(exam.getId());
        if (questions.isEmpty()) {
            throw new BadRequestException("No questions found for this exam");
        }

        // Calculate results
        int totalQuestions = questions.size();
        int attemptedQuestions = 0;
        int correctAnswers = 0;
        int wrongAnswers = 0;
        double obtainedMarks = 0.0;

        Map<Long, String> submittedAnswers = request.getAnswers();

        for (Question question : questions) {
            String submittedAnswer = submittedAnswers.get(question.getId());
            if (submittedAnswer != null && !submittedAnswer.trim().isEmpty()) {
                attemptedQuestions++;
                if (question.getCorrectAnswer().equalsIgnoreCase(submittedAnswer.trim())) {
                    correctAnswers++;
                    obtainedMarks += question.getMarks();
                } else {
                    wrongAnswers++;
                }
            }
        }

        // Calculate percentage
        double percentage = (obtainedMarks / exam.getTotalMarks()) * 100;
        
        // Determine pass/fail
        Result.Status status = obtainedMarks >= exam.getPassingMarks() ? Result.Status.PASS : Result.Status.FAIL;

        // Get attempt number
        Integer attemptNumber = examAttemptService.getAttemptCount(exam.getId(), currentUser.getId()) + 1;

        // Create result
        Result result = new Result();
        result.setExamId(exam.getId());
        result.setUserId(currentUser.getId());
        result.setAttemptNumber(attemptNumber);
        result.setTotalQuestions(totalQuestions);
        result.setAttemptedQuestions(attemptedQuestions);
        result.setCorrectAnswers(correctAnswers);
        result.setWrongAnswers(wrongAnswers);
        result.setTotalMarks(exam.getTotalMarks());
        result.setObtainedMarks(obtainedMarks);
        result.setPercentage(percentage);
        result.setStatus(status);
        result.setTimeTaken(request.getTimeTaken());

        // Increment attempt count
        examAttemptService.incrementAttempt(exam.getId(), currentUser.getId());

        return resultRepository.save(result);
    }

    public List<Result> getResultsByUserId(Long userId) {
        return resultRepository.findByUserId(userId);
    }

    public List<Result> getResultsByExamId(Long examId) {
        if (examId != null) {
            return resultRepository.findByExamIdWithUserAndExam(examId);
        }
        return resultRepository.findAllWithUserAndExam();
    }

    public List<Result> getCurrentUserResults() {
        User currentUser = userService.getCurrentUser();
        return getResultsByUserId(currentUser.getId());
    }

    public Result getResultById(Long id) {
        return resultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found"));
    }

    public List<Result> getAllResults() {
        return resultRepository.findAllWithUserAndExam();
    }
}
