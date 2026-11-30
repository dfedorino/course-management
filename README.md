# Course Management

Учебная платформа на Spring Boot + Spring Data JPA + Hibernate + PostgreSQL.

## Установка

Требуется: Java 21, Docker (для запуска через compose) **или** PostgreSQL 16+ для локального
запуска.

```bash
git clone <repo> && cd course-management
```

## Запуск

```bash
docker compose up -d --build
# приложение: http://localhost:8080
```

### Демо-данные

В `dev`-профиле `DemoDataInitializer` автоматически создаёт:

- **Teachers:** `alice@example.com`, `bob@example.com`
- **Students:** `charlie@example.com`, `diana@example.com`, `eve@example.com`
- **Admin:** `admin@example.com`
- 3 курса, модули, уроки, задания, тест, отзывы, зачисления

Проверка:

```bash
curl http://localhost:8080/api/courses
curl http://localhost:8080/api/enrollments/by-course/1
```

## API

Базовый путь: `/api`. Все эндпоинты возвращают JSON.

| Ресурс           | Эндпоинты                                                                                                                                                                                               |
|------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Users            | `GET/POST /users`, `GET/PUT/DELETE /users/{id}`, `GET /users/by-email/{email}`                                                                                                                          |
| Profile          | `GET/PUT /users/{userId}/profile`                                                                                                                                                                       |
| Categories       | `GET/POST /categories`, `GET/PUT/DELETE /categories/{id}`, `GET /categories/by-name/{name}`                                                                                                             |
| Tags             | `GET/POST /tags`, `GET/PUT/DELETE /tags/{id}`, `GET /tags/by-name/{name}`                                                                                                                               |
| Courses          | `GET/POST /courses`, `GET/PUT/DELETE /courses/{id}`, `PUT /courses/{id}/category`, `/teacher`, `/tags`                                                                                                  |
| Enrollments      | `POST /enrollments`, `GET /enrollments/{id}`, `GET /enrollments/by-student/{id}`, `/by-course/{id}`, `POST /enrollments/{id}/complete`, `POST /enrollments/{id}/cancel` (отписка, статус → `CANCELLED`) |
| Modules          | `GET/POST /modules`, `GET/PUT/DELETE /modules/{id}`, `GET /modules/by-course/{courseId}`                                                                                                                |
| Lessons          | `GET/POST /lessons`, `GET/PUT/DELETE /lessons/{id}`, `GET /lessons/by-module/{moduleId}`                                                                                                                |
| Assignments      | `GET/POST /assignments`, `GET/PUT/DELETE /assignments/{id}`, `GET /assignments/by-lesson/{lessonId}`                                                                                                    |
| Submissions      | `POST /submissions`, `GET /submissions/{id}`, `GET /submissions/by-assignment/{id}`, `/by-student/{id}`, `PUT /submissions/{id}/content`, `POST /submissions/{id}/grade`                                |
| Quizzes          | `POST /quizzes/lesson`, `/module`, `/course`, `GET/PUT/DELETE /quizzes/{id}`, `GET /quizzes/{id}/questions`, `POST /quizzes/{id}/questions`, `POST /quizzes/questions/{id}/options`                     |
| Quiz submissions | `POST /quiz-submissions`, `GET /quiz-submissions/{id}`, `/by-quiz/{id}`, `/by-student/{id}`                                                                                                             |
| Reviews          | `POST /reviews`, `GET/PUT/DELETE /reviews/{id}`, `GET /reviews/by-course/{id}`, `/by-student/{id}`                                                                                                      |

**Коды ответов:** 
- `200` (OK), 
- `201` (Created + `Location`), 
- `204` (No Content), 
- `400` (Bean Validation), 
- `404` (NotFoundException), 
- `409` (BusinessRuleException / data integrity).

Пример:

```bash
curl -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alice","email":"alice@example.com","role":"TEACHER"}'
```

Ошибки возвращаются в формате:

```json
{
  "timestamp": "...",
  "status": 404,
  "error": "Not Found",
  "message": "...",
  "path": "/api/users/999"
}
```

## Архитектура

```
com.dfedorino.coursemanagement
├── domain/       JPA-сущности (17 + @Embeddable Profile)
├── repository/   Spring Data JPA репозитории
├── service/      Бизнес-логика + @Transactional
├── mapper/       MapStruct (entity ↔ DTO)
├── dto/          Records (request/response)
├── controller/   REST-контроллеры
├── exception/    NotFoundException, BusinessRuleException, GlobalExceptionHandler
└── config/       DemoDataInitializer (dev-профиль)
```

**Модель данных:** 
- `User` (со встроенным `Profile`)
- `Category`
- `Tag`
- `Course`
- `Enrollment`
- `Module`
- `Lesson`
- `Assignment`
- `Submission`
- `QuizEntity` (abstract, `SINGLE_TABLE`)
  - `LessonQuizEntity`
  - `ModuleQuizEntity`
  - `CourseQuizEntity`
- `Question`
- `AnswerOption`
- `QuizSubmission`
- `CourseReview`

Связи: 
- `@OneToOne`
- `@OneToMany`/`@ManyToOne`,
- `@ManyToMany`

**Профили:**

- `dev` — PostgreSQL, `ddl-auto: update`, демо-данные
- `test` — H2 in-memory, `ddl-auto: create-drop`
- `prod` — PostgreSQL, `ddl-auto: validate`, без демо-данных

## Тестирование

```bash
./mvnw clean test
```

Тесты на H2 (профиль `test`). Покрытие:

- **Сервисные** — все 12 сервисов (юнит + интеграционные через `@SpringBootTest`)
- **Контроллерные** — `MockMvc` для всех REST-эндпоинтов
- **Интеграционные**
  - `RepositoryCrudTest` (прямой CRUD)
  - `CascadeTest` (каскадные удаления)
- **Lazy Loading** — `LazyLoadingDemoTest` (`LazyInitializationException` на detached-сущностях,
  решения через `@Transactional` / `Hibernate.initialize()` / DTO)

CI: GitHub Actions (`.github/workflows/ci.yml`) — сборка, тесты и Docker build на каждый push/PR.