package com.example.lms.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record CreateQuizSimpleRequest(@NotNull String title) {} // вопросы создадим из примера/сервиса или расширите при желании
public record TakeQuizRequest(@NotNull Long studentId, @NotNull Map<Long, Long> answers) {}