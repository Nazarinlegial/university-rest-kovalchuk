# University Management REST API

RESTful API системи управління університетом. Управління студентами, викладачами, курсами та зарахуваннями, обчислення GPA, фільтрація, транскрипти.

**Стек:** Java 21 · Spring Boot 3.3 · Spring Data JPA · PostgreSQL · Springdoc OpenAPI · JUnit 5 + Mockito · H2 (тести) · Gradle.

## Можливості

- **CRUD** для `Student`, `Teacher`, `Course` (з валідацією, правильними HTTP-статусами)
- **Enrollment**: зарахування на курс, виставлення оцінки, оплата, транскрипт із GPA
- **Фільтрація й пошук**: студенти за статусом / роком навчання; курси за викладачем / кредитами; пошук за частиною ПІБ/email
- **Звіти**: студенти з неоплаченими курсами; топ-N студентів за GPA; середній GPA по курсу (з фільтром за роком/семестром)
- **GPA** — зважений по кредитах (`Σ gradePoint · credits / Σ credits`)
- **Swagger UI** — автоматична документація всіх ендпоінтів
- **Централізована обробка помилок** через `@RestControllerAdvice` (404/400/500)
- **Тести**: unit (Mockito) + integration (MockMvc + H2)

## Архітектура (багатошарова)

```
controller  →  service  →  repository  →  PostgreSQL
   (REST)     (логіка, GPA)   (Spring Data JPA)
```

Пакети: `ua.university.sms.{controller, service, repository, model.entity, model.dto, exception, util}`.

## Запуск

1. **Створи базу** у PostgreSQL (один раз):
   ```sql
   CREATE DATABASE university;
   ```
2. **Встанови змінні оточення** для підключення до PostgreSQL. Приклад усіх потрібних змінних — у файлі [`.env.example`](.env.example):
   ```bash
   export DB_URL="jdbc:postgresql://localhost:5432/university"
   export DB_USERNAME=postgres
   export DB_PASSWORD=postgres
   ```
   (або скопіюй `.env.example` у `.env`, підстав свої значення і завантаж: `set -a; source .env; set +a`)
3. **Запусти застосунок**:
   ```bash
   ./gradlew bootRun
   ```

- Сервер: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>

## Стартові (demo) дані

⚠️ **Важливо:** при кожному старті застосунок **автоматично**:
- створює таблиці (Hibernate, `ddl-auto=update`),
- наповнює БД demo-даними з [`src/main/resources/data.sql`](src/main/resources/data.sql) — ідемпотентно (`ON CONFLICT DO NOTHING`), тож повторні запуски безпечні.

У базі з'являються для тестування **3 викладачі, 5 студентів, 5 курсів, 10 зарахувань** (з оцінками й оплатами). Тобто після `./gradlew bootRun` одразу можна тикати ендпоінти у Swagger **без ручного створення даних** — лічильники auto-increment вже синхронізовані, нові записи не конфліктують із demo-даними.

> Секретів у коді немає — `application.yml` використовує плейсхолдери `${DB_URL}` / `${DB_USERNAME}` / `${DB_PASSWORD}`, а `.env` додано до `.gitignore`.

## Ендпоінти

### Students (`/api/students`)
| Метод | Шлях | Опис |
|-------|------|------|
| GET   | `/api/students?status=&year=` | Список з фільтрацією |
| GET   | `/api/students/search?q=` | Пошук за ПІБ/email |
| GET   | `/api/students/unpaid` | Студенти з неоплаченими курсами |
| GET   | `/api/students/top?n=` | Топ-N за GPA |
| GET   | `/api/students/{id}` | Один студент |
| POST  | `/api/students` | Створити (201) |
| PUT   | `/api/students/{id}` | Оновити |
| DELETE| `/api/students/{id}` | Видалити (204) |
| GET   | `/api/students/{id}/transcript` | Транскрипт із GPA |

### Teachers (`/api/teachers`) · Courses (`/api/courses`)
CRUD (POST/GET/PUT/DELETE). Courses підтримують `?teacherId=&credits=`; `GET /api/courses/{id}/gpa?year=&semester=` — середній GPA.

### Enrollments (`/api/enrollments`)
| POST | `/api/enrollments` | Зарахувати студента на курс |
| PUT  | `/api/enrollments/{id}/grade` | Виставити оцінку |
| PUT  | `/api/enrollments/{id}/paid` | Позначити оплату |

## Тести

```bash
./gradlew test
```

Юніт (`StudentServiceTest`, `GpaCalculatorTest`) + інтеграційні (`StudentControllerIT`, H2).
