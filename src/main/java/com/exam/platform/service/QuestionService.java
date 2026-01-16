package com.exam.platform.service;

import com.exam.platform.dto.QuestionRequest;
import com.exam.platform.exception.BadRequestException;
import com.exam.platform.exception.ResourceNotFoundException;
import com.exam.platform.exception.UnauthorizedException;
import com.exam.platform.model.Question;
import com.exam.platform.model.User;
import com.exam.platform.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ExamService examService;

    @Autowired
    private UserService userService;

    public Question createQuestion(QuestionRequest request) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new UnauthorizedException("Only admins can create questions");
        }

        // Verify exam exists and user has permission
        var exam = examService.getExamById(request.getExamId());
        if (exam.getCreatedBy() == null || !exam.getCreatedBy().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to add questions to this exam");
        }

        if (!request.getCorrectAnswer().matches("[ABCD]")) {
            throw new BadRequestException("Correct answer must be A, B, C, or D");
        }

        Question question = new Question();
        question.setExamId(request.getExamId());
        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectAnswer(request.getCorrectAnswer().toUpperCase());
        question.setMarks(request.getMarks() != null ? request.getMarks() : 1);
        question.setCategory(request.getCategory());
        question.setTags(request.getTags());
        question.setImageUrl(request.getImageUrl());

        return questionRepository.save(question);
    }

    public Question updateQuestion(Long id, QuestionRequest request) {
        Question question = getQuestionById(id);
        User currentUser = userService.getCurrentUser();
        
        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new UnauthorizedException("Only admins can update questions");
        }

        var exam = examService.getExamById(question.getExamId());
        if (exam.getCreatedBy() == null || !exam.getCreatedBy().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to update this question");
        }

        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectAnswer(request.getCorrectAnswer().toUpperCase());
        question.setMarks(request.getMarks());
        question.setCategory(request.getCategory());
        question.setTags(request.getTags());
        question.setImageUrl(request.getImageUrl());

        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {
        Question question = getQuestionById(id);
        User currentUser = userService.getCurrentUser();
        
        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new UnauthorizedException("Only admins can delete questions");
        }

        var exam = examService.getExamById(question.getExamId());
        if (exam.getCreatedBy() == null || !exam.getCreatedBy().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to delete this question");
        }

        questionRepository.delete(question);
    }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
    }

    public List<Question> getQuestionsByExamId(Long examId) {
        return questionRepository.findByExamId(examId);
    }

    public List<Question> getQuestionsByExamIdAndCategory(Long examId, String category) {
        return questionRepository.findByExamIdAndCategory(examId, category);
    }
}
