# Приложение 'Мой блог'
## Бэкенд приложение-блог на Java с использованием Spring Framework, работающий в сервлет-контейнере Tomcat
### Бэкенд работает в сервлет-контейнере Tomcat, принимает REST-запросы от фронтенда на http://localhost:8080/, отправляет SQL-запросы на создание/получение/изменение/удаление данных в БД PostgreSQL

## Требования

- Java 21
- Tomcat 10.1+
- Docker (для PostgreSQL)

## Запуск

1. Поднять PostgreSQL:
   ```bash
   docker compose up -d
   ```
   Параметры подключения — в `src/main/resources/application.properties`. Таблицы создаются автоматически при старте из `schema.sql`.

2. Собрать приложение:
   ```bash
   ./gradlew build
   ```
   Готовый файл: `build/libs/my-blog-back-app.war`.

3. Скопировать war в `webapps` Tomcat под именем `ROOT.war`, чтобы API было доступно по адресу `http://localhost:8080/api/...`, и запустить Tomcat.

## Тесты

```bash
./gradlew test
```

Юнит-тесты сервисов и контроллеров используют моки, интеграционные тесты контроллеров — базу H2 в памяти. PostgreSQL для тестов не нужен.
