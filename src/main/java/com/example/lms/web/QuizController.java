package com.example.lms.web;

import com.example.lms.entity.Quiz;
import com.example.lms.entity.QuizSubmission;
import com.example.lms.service.QuizService;
import com.example.lms.web.dto.TakeQuizRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService quizService;

    // Простой конструктор квиза с 2 вопросами по умолчанию (для краткости)
    @PostMapping("/modules/{id}/quiz")
    public Quiz createSimple(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> ignore) {
        return quizService.createSimpleQuizForModule(id, "Тест модуля",
                Map.of(
                        "JPA — это?", List.of(
                                new QuizService.OptionDTO("Спецификация Java для ORM", true),
                                new QuizService.OptionDTO("Фреймворк БД", false)
                        ),
                        "FetchType.LAZY — это:", List.of(
                                new QuizService.OptionDTO("Ленивая загрузка связанных данных", true),
                                new QuizService.OptionDTO("Мгновенная загрузка", false)
                        )
                ));
    }

    @PostMapping("/quizzes/{id}/take")
    public QuizSubmission take(@PathVariable Long id, @RequestBody @Valid TakeQuizRequest req) {
        return quizService.takeQuiz(id, req.studentId(), req.answers());
    }

    @GetMapping("/users/{id}/quizzes")
    public List<QuizSubmission> myResults(@PathVariable Long id) {
        return quizService.getResultsByStudent(id);
    }
}