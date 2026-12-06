# hr-account

Backend личного кабинета сотрудника на Jmix 2.8.5 и Java 17.

## Сборка

В Windows выполните `./gradlew.bat bootJar`. В Linux и macOS можно выполнить `./gradlew bootJar`. Gradle Wrapper загрузит зависимости при первой сборке. Приложение использует PostgreSQL и применяет миграции Liquibase при запуске. Для запуска всего приложения используйте репозиторий `hr-docker-compose`.

## API

| Метод и путь | Назначение |
|---|---|
| `GET /rest/userInfo`, `GET /rest/permissions` | Текущий пользователь и его права |
| `GET /rest/entities/{entity}` | Список доступных сущностей через Jmix Entity API |
| `POST /rest/services/{service}/{method}` | Создание, редактирование и отклонение записей |
| `PUT /rest/vacations/{id}/order/details` | Номер и дата приказа об отпуске |
| `POST /rest/vacations/{id}/order/hr-sign` | Согласование приказа отделом кадров |
| `GET /rest/export/vacations/{id}/order` | Скачать приказ |
| `GET /rest/export/vacations/{id}/acknowledgment` | Скачать лист ознакомления |
| `GET /rest/notifications` | Уведомления текущего пользователя |

Сервисы записей доступны под именами `vacationService`, `absenceService`, `sickLeaveService` и `businessTripService`. API использует авторизацию Bearer и ограничения доступа Jmix.
