package com.exam.platform.controller;

import com.exam.platform.dto.ApiResponse;
import com.exam.platform.dto.ExamRequest;
import com.exam.platform.dto.QuestionRequest;
import com.exam.platform.model.Exam;
import com.exam.platform.model.Question;
import com.exam.platform.model.Result;
import com.exam.platform.service.ExamService;
import com.exam.platform.service.ExportService;
import com.exam.platform.service.QuestionService;
import com.exam.platform.service.ResultService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ExamService examService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private ExportService exportService;

    // Exam Management
    @GetMapping("/exams")
    public ResponseEntity<ApiResponse<List<Exam>>> getAllExams() {
        List<Exam> exams = examService.getAllExams();
        return ResponseEntity.ok(ApiResponse.success(exams));
    }

    @PostMapping("/exams")
    public ResponseEntity<ApiResponse<Exam>> createExam(@Valid @RequestBody ExamRequest request) {
        Exam exam = examService.createExam(request);
        return ResponseEntity.ok(ApiResponse.success("Exam created successfully", exam));
    }

    @PutMapping("/exams/{id}")
    public ResponseEntity<ApiResponse<Exam>> updateExam(@PathVariable Long id, 
                                                        @Valid @RequestBody ExamRequest request) {
        Exam exam = examService.updateExam(id, request);
        return ResponseEntity.ok(ApiResponse.success("Exam updated successfully", exam));
    }

    @DeleteMapping("/exams/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return ResponseEntity.ok(ApiResponse.success("Exam deleted successfully", null));
    }

    // Question Management
    @GetMapping("/questions/exam/{examId}")
    public ResponseEntity<ApiResponse<List<Question>>> getQuestionsByExam(@PathVariable Long examId) {
        try {
            List<Question> questions = questionService.getQuestionsByExamId(examId);
            return ResponseEntity.ok(ApiResponse.success(questions));
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to load questions: " + e.getMessage()));
        }
    }

    @PostMapping("/questions")
    public ResponseEntity<ApiResponse<Question>> createQuestion(@Valid @RequestBody QuestionRequest request) {
        Question question = questionService.createQuestion(request);
        return ResponseEntity.ok(ApiResponse.success("Question created successfully", question));
    }

    @PutMapping("/questions/{id}")
    public ResponseEntity<ApiResponse<Question>> updateQuestion(@PathVariable Long id, 
                                                                 @Valid @RequestBody QuestionRequest request) {
        Question question = questionService.updateQuestion(id, request);
        return ResponseEntity.ok(ApiResponse.success("Question updated successfully", question));
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok(ApiResponse.success("Question deleted successfully", null));
    }

    // Results Management
    @GetMapping("/results")
    public ResponseEntity<ApiResponse<List<Result>>> getAllResults() {
        List<Result> results = resultService.getAllResults();
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/results/exam/{examId}")
    public ResponseEntity<ApiResponse<List<Result>>> getResultsByExam(@PathVariable Long examId) {
        List<Result> results = resultService.getResultsByExamId(examId);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    // Export Results
    @GetMapping("/results/export/excel")
    public ResponseEntity<byte[]> exportResultsToExcel(@RequestParam(required = false) Long examId) {
        try {
            byte[] excelData = exportService.exportResultsToExcel(examId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            String filename = examId != null 
                ? "exam_" + examId + "_results.xlsx"
                : "all_results.xlsx";
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/results/export/csv")
    public ResponseEntity<byte[]> exportResultsToCSV(@RequestParam(required = false) Long examId) {
        try {
            byte[] csvData = exportService.exportResultsToCSV(examId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            String filename = examId != null 
                ? "exam_" + examId + "_results.csv"
                : "all_results.csv";
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csvData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
