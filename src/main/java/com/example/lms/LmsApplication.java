package com.example.lms;

import com.example.lms.entity.*;
import com.example.lms.repository.*;
import com.example.lms.service.AssignmentService;
import com.example.lms.service.CourseService;
import com.example.lms.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class LmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(LmsApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            CourseService courseService,
            ModuleRepository moduleRepository,
            LessonRepository lessonRepository,
            AssignmentService assignmentService,
            QuizService quizService
    ) {
        return args -> {
            if (userRepository.count() > 0) return;

            // Users
            User teacher = userRepository.save(User.builder().name("Teacher One").email("teacher@example.com").role(Role.INSTRUCTOR).build());
            User studentA = userRepository.save(User.builder().name("Student A").email("studA@example.com").role(Role.STUDENT).build());
            User studentB = userRepository.save(User.builder().name("Student B").email("studB@example.com").role(Role.STUDENT).build());

            // Category
            Category cat = categoryRepository.save(Category.builder().name("Программирование").build());

            // Course + Module + Lesson
            var course = courseService.createCourse("Основы Hibernate", "Быстрый старт с JPA/Hibernate", cat.getId(), teacher.getId(), List.of("ORM", "Java"));
            var m1 = courseService.addModule(course.getId(), "Введение в ORM");
            var m2 = courseService.addModule(course.getId(), "Связи и каскады");

            var l11 = courseService.addLesson(m1.getId(), "Что такое ORM", "ORM — это ...");
            var l12 = courseService.addLesson(m1.getId(), "JPA аннотации", "Основные аннотации ...");
            var l21 = courseService.addLesson(m2.getId(), "OneToMany/ManyToOne", "Как моделировать связи");
            lessonRepository.save(LessonResource.builder().lesson(l11).type("link").url("https://hibernate.org/orm/what-is-an-orm/").build());
            lessonRepository.save(LessonResource.builder().lesson(l12).type("link").url("https://docs.oracle.com/javaee/7/api/javax/persistence/package-summary.html").build());

            // Enrollment
            courseService.enrollStudent(course.getId(), studentA.getId());
            courseService.enrollStudent(course.getId(), studentB.getId());

            // Assignment + Submission
            var a1 = assignmentService.createAssignment(l11.getId(), "Домашка #1", "Простые вопросы по лекции", Instant.now().plusSeconds(86400));
            assignmentService.submitAssignment(a1.getId(), studentA.getId(), "Ответы студента A");
            assignmentService.submitAssignment(a1.getId(), studentB.getId(), "Ответы студента B");

            // Quiz + Take quiz
            var quiz = quizService.createSimpleQuizForModule(m1.getId(), "Тест по модулю 1",
                    Map.of(
                            "ORM — это?", List.of(
                                    new QuizService.OptionDTO("Объектно-реляционное отображение", true),
                                    new QuizService.OptionDTO("Реляционно-объектное отображение", false),
                                    new QuizService.OptionDTO("СУБД", false)
                            ),
                            "Аннотация @Entity означает:", List.of(
                                    new QuizService.OptionDTO("Класс — сущность JPA", true),
                                    new QuizService.OptionDTO("Таблица ManyToMany", false)
                            )
                    ));
            quizService.takeQuiz(quiz.getId(), studentA.getId(), Map.of(
                    quiz.getQuestions().get(0).getId(), quiz.getQuestions().get(0).getOptions().get(0).getId(),
                    quiz.getQuestions().get(1).getId(), quiz.getQuestions().get(1).getOptions().get(0).getId()
            ));
        };
    }
}