package com.example.lms.service;

import com.example.lms.entity.*;
import com.example.lms.repository.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class QuizService {
    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final UserRepository userRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;

    @Data @AllArgsConstructor
    public static class OptionDTO {
        private String text;
        private boolean correct;
    }

    @Transactional
    public Quiz createSimpleQuizForModule(Long moduleId, String title, Map<String, List<OptionDTO>> questions) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module not found: " + moduleId));
        Quiz quiz = Quiz.builder().module(module).title(title).build();
        quiz = quizRepository.save(quiz);
        for (var entry : questions.entrySet()) {
            Question q = Question.builder().quiz(quiz).text(entry.getKey()).multipleChoice(false).build();
            q = questionRepository.save(q);
            for (var opt : entry.getValue()) {
                AnswerOption ao = AnswerOption.builder().question(q).text(opt.getText()).correct(opt.isCorrect()).build();
                answerOptionRepository.save(ao);
            }
        }
        return quizRepository.findById(quiz.getId()).orElseThrow();
    }

    @Transactional
    public QuizSubmission takeQuiz(Long quizId, Long studentId, Map<Long, Long> answers) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NotFoundException("Quiz not found: " + quizId));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("User not found: " + studentId));
        int total = 0, score = 0;
        for (Question q : quiz.getQuestions()) {
            total++;
            Long selectedOptionId = answers.get(q.getId());
            if (selectedOptionId == null) continue;
            Optional<AnswerOption> opt = q.getOptions().stream().filter(o -> Objects.equals(o.getId(), selectedOptionId)).findFirst();
            if (opt.isPresent() && opt.get().isCorrect()) score++;
        }
        boolean passed = total == 0 ? false : (score * 100 / total) >= 60;
        QuizSubmission res = QuizSubmission.builder()
                .quiz(quiz).student(student).score(score).total(total).passed(passed).submittedAt(Instant.now())
                .build();
        return quizSubmissionRepository.save(res);
    }

    @Transactional(readOnly = true)
    public List<QuizSubmission> getResultsByStudent(Long studentId) {
        return quizSubmissionRepository.findByStudentId(studentId);
    }
}