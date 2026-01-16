package com.exam.platform.dto;

import java.util.Map;

public class ExamSubmissionRequest {
    private Long examId;
    private Map<Long, String> answers; // questionId -> selectedAnswer (A, B, C, or D)
    private Integer timeTaken; // in seconds

    public ExamSubmissionRequest() {}

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Map<Long, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }

    public Integer getTimeTaken() {
        return timeTaken;
    }

    public void setTimeTaken(Integer timeTaken) {
        this.timeTaken = timeTaken;
    }
}
