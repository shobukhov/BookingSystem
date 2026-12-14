# BookingSystem

Backend-приложение для бронирования переговорных комнат на Java и Spring Boot.

A Spring Boot backend for meeting room booking, featuring a REST API, layered architecture, PostgreSQL persistence, Spring Data JPA, request validation, centralized exception handling, and automated testing.

## Технологии

- Java 25
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- Hibernate
- PostgreSQL 17
- Jakarta Validation
- Docker Compose
- Gradle
- JUnit, AssertJ, Mockito, MockMvc

## Функциональность

- Полный CRUD для переговорных комнат.
- Проверка уникальности названий комнат.
- Валидация входящих запросов.
- Централизованная обработка исключений через `@RestControllerAdvice`.
- Формирование ответов об ошибках с использованием `ProblemDetail` (RFC 9457).
- Постоянное хранение данных в PostgreSQL.

## Архитектура

Приложение использует трёхслойную архитектуру (Three-Layer Architecture):

- **Controller** — обработка HTTP-запросов.
- **Service** — бизнес-логика.
- **Repository** — доступ к данным.

Внедрение зависимостей осуществляется через конструкторы (Constructor Injection).

Модель предметной области `Room` отделена от JPA-сущности `RoomEntity`. Адаптер `PostgresRoomRepository` реализует интерфейс `RoomRepository` и взаимодействует с базой данных через `JpaRoomRepository`.

Реализация `InMemoryRoomRepository` сохранена как альтернативное хранилище.

## REST API

| Метод | Endpoint | Описание |
| --- | --- | --- |
| `GET` | `/api/rooms` | Получение всех комнат |
| `GET` | `/api/rooms/{id}` | Получение комнаты по ID |
| `POST` | `/api/rooms` | Создание комнаты |
| `PUT` | `/api/rooms/{id}` | Обновление комнаты |
| `DELETE` | `/api/rooms/{id}` | Удаление комнаты |

Пример создания или обновления комнаты:

```json
{
    "name": "B724",
    "capacity": 6
}
```

### HTTP-статусы

| Код | Описание |
| --- | --- |
| `200 OK` | Успешное получение или обновление комнаты |
| `201 Created` | Комната создана |
| `204 No Content` | Комната удалена |
| `400 Bad Request` | Некорректные входные данные |
| `404 Not Found` | Комната не найдена |
| `409 Conflict` | Конфликт названий, обнаруженный сервисом |

## База данных

Данные хранятся в PostgreSQL и сохраняются после перезапуска приложения.

PostgreSQL запускается в Docker-контейнере. Для постоянного хранения данных используется Docker Volume.

На текущем этапе схема базы данных управляется Hibernate через `ddl-auto=update`.

## Запуск

**Требования:** JDK 25, Docker и Docker Compose.

Создайте файл `.env` на основе `.env.example` и укажите пароль базы данных.

```bash
cp .env.example .env
```

Запустите PostgreSQL:

```bash
docker compose up -d
```

Загрузите переменные окружения и запустите приложение:

```bash
set -a
source .env
set +a

./gradlew bootRun
```

Приложение доступно по адресу `http://localhost:8080/api/rooms`.

## Тестирование

- `InMemoryRoomRepositoryTests` — тестирование репозитория в памяти.
- `RoomServiceTests` — модульное тестирование бизнес-логики с Mockito.
- `RoomControllerTests` — тестирование REST API с MockMvc.
- `BookingSystemApplicationTests` — проверка загрузки контекста Spring Boot.

Для запуска полного набора тестов локально необходимо запустить PostgreSQL и загрузить переменные окружения, как описано выше.

```bash
./gradlew clean test
```

## Текущее состояние

Реализован модуль управления переговорными комнатами. Функциональность бронирования и аутентификации находится в планах.

## Лицензия

[MIT License](LICENSE).