package com.exam.platform.controller;

import com.exam.platform.dto.ApiResponse;
import com.exam.platform.dto.ExamSubmissionRequest;
import com.exam.platform.model.Exam;
import com.exam.platform.model.Question;
import com.exam.platform.model.Result;
import com.exam.platform.service.ExamAttemptService;
import com.exam.platform.service.ExamService;
import com.exam.platform.service.QuestionService;
import com.exam.platform.service.ResultService;
import com.exam.platform.service.UserService;
import com.exam.platform.util.RandomizationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    @Autowired
    private ExamService examService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private ExamAttemptService examAttemptService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Exam>>> getAvailableExams() {
        List<Exam> exams = examService.getAvailableExams();
        return ResponseEntity.ok(ApiResponse.success(exams));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Exam>> getExamById(@PathVariable Long id) {
        Exam exam = examService.getExamById(id);
        return ResponseEntity.ok(ApiResponse.success(exam));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getExamQuestions(@PathVariable Long id) {
        Exam exam = examService.getExamById(id);
        
        // Validate exam availability
        if (!examService.isExamAvailable(exam)) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Exam is not available at this time"));
        }

        // Validate attempt
        examAttemptService.validateAttempt(exam, userService.getCurrentUser());

        // Get questions and randomize order
        List<Question> questions = questionService.getQuestionsByExamId(id);
        List<Question> shuffledQuestions = RandomizationUtil.shuffle(questions);

        // Shuffle options for each question and create response
        List<Map<String, Object>> response = new ArrayList<>();
        for (Question question : shuffledQuestions) {
            Map<String, String> shuffledOptions = RandomizationUtil.shuffleOptions(
                    question.getOptionA(), question.getOptionB(), 
                    question.getOptionC(), question.getOptionD()
            );
            
            String mappedCorrectAnswer = RandomizationUtil.mapCorrectAnswer(
                    question.getCorrectAnswer(), shuffledOptions,
                    question.getOptionA(), question.getOptionB(),
                    question.getOptionC(), question.getOptionD()
            );

            Map<String, Object> questionData = new HashMap<>();
            questionData.put("id", question.getId());
            questionData.put("questionText", question.getQuestionText());
            questionData.put("options", shuffledOptions);
            questionData.put("correctAnswer", mappedCorrectAnswer); // For validation on backend
            questionData.put("marks", question.getMarks());
            questionData.put("imageUrl", question.getImageUrl());
            
            response.add(questionData);
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/attempts")
    public ResponseEntity<ApiResponse<Integer>> getAttemptCount(@PathVariable Long id) {
        Integer attemptCount = examAttemptService.getAttemptCount(id, userService.getCurrentUser().getId());
        return ResponseEntity.ok(ApiResponse.success(attemptCount));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<Result>> submitExam(@PathVariable Long id, 
                                                          @RequestBody ExamSubmissionRequest request) {
        request.setExamId(id);
        Result result = resultService.submitExam(request);
        return ResponseEntity.ok(ApiResponse.success("Exam submitted successfully", result));
    }
}
