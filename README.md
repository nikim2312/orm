# 🎓 Simple LMS
**Учебная система** на базе **Spring Boot**, **JPA** и **PostgreSQL**

---

## 🔧 Запуск проекта

1. **Поднимите базу данных PostgreSQL**
   ```bash
   docker compose up -d

2. **Настройте переменные окружения**
  ```bash
export DB_URL=jdbc:postgresql://localhost:5432/lms
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
```
3. **Запустите приложение**
````
mvn spring-boot:run
````
4. **Проверьте документацию API (Swagger UI)**
````
👉 http://localhost:8080/swagger-ui.html
````

**🌐 Основные REST-эндпойнты**
            
**Курсы**

Создать курс
````
POST /api/courses

{
"title": "Название курса",
"description": "Описание курса",
"categoryId": 0,
"teacherId": 0,
"tags": ["ORM", "Framework"]
}
````
````
Получить курс по ID
GET /api/courses/{id}
(возвращает полную структуру курса)
````
````
Записать пользователя на курс
POST /api/courses/{id}/enroll?user={userId}
````

**Модули и уроки**

````
Добавить модуль в курс
POST /api/courses/{id}/modules

{"title": "Название модуля"}
````

````
Добавить урок в модуль
POST /api/modules/{id}/lessons

{"title": "Название урока", "content": "..."}
````

**Задания**
````
Создать задание
POST /api/assignments

{
"lessonId": 0,
"title": "Название",
"description": "...",
"deadline": "2025-11-17T23:59:59Z"
}
````
````
Отправить решение на проверку
POST /api/assignments/{id}/submit

{"studentId": 0, "content": "Ответ"}
````

````
Посмотреть список отправленных работ пользователя
GET /api/users/{id}/assignments
````

**Квизы**
````
Создать квиз для модуля (пример: 2 вопроса)
POST /api/modules/{id}/quiz
````
````
Пройти квиз
POST /api/quizzes/{id}/take

{"studentId": 0, "answers": {"<questionId>": "<answerOptionId>"}}
````
````
Посмотреть результаты квизов пользователя
GET /api/users/{id}/quizzes
````
**🧩 Данные при первом запуске**

**Приложение автоматически создаёт тестовые данные через CommandLineRunner:

1) Преподавателя и двух студентов

2) Категорию и курс «Основы Hibernate»

3) Два модуля и несколько уроков

4) Записи студентов на курс

5) Пример задания с отправками

6) Квиз с результатом одного студента

**🗃️ Структура данных (15+ сущностей)**

1) Пользователи и роли: User, Role

2) Курсы и категории: Course, Category, Tag

3) Учебный контент: Module, Lesson, LessonResource

4) Записи и оценки: Enrollment, Assignment, Submission

5) Тестирование: Quiz, Question, AnswerOption, QuizSubmission

Отзывы: CourseReview

**Связи:**

1-M, M-1, 1-1 и M-M

Course → Module → Lesson и Lesson → Assignment используют каскады

Загрузка ленивых связей (LAZY) включена по умолчанию

**⚙️ Работа с ленивой загрузкой**

В основном приложении активировано spring.jpa.open-in-view=true, что упрощает доступ к связанным данным при работе через REST.

В тестах это значение отключено (false), чтобы можно было наблюдать LazyInitializationException при выходе за границы транзакции.

**🧪 Тестирование**

Интеграционные тесты покрывают:

Создание курса, модулей, уроков

Запись студентов и отправку решений

Создание и прохождение квиза

Проверку LazyInitializationException

**Запуск тестов:**
````
mvn test
````
