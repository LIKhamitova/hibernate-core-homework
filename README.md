# Spring Core Bank Solution

Консольное учебное банковское приложение на Java + Spring Core + Hibernate.

## Что умеет
- создавать пользователей;
- показывать всех пользователей и их счета;
- создавать дополнительные счета;
- пополнять и снимать деньги;
- переводить между счетами (с комиссией для разных пользователей);
- закрывать счет с переносом остатка;
- завершать работу по команде `EXIT` или при окончании ввода (EOF).

## Технологии
- Java 21
- Spring Framework 6.1.5 (`spring-context`)
- Hibernate ORM 7.4.1.Final (`hibernate-core`)
- PostgreSQL 16 (драйвер) 42.7.3 (`postgresql`) 
- Конфигурация через `@Configuration`, `@PropertySource`, `@Component`, `@Value`
- Данные хранятся в БД PostgreSQL, размещенной в Docker-контейнере
- Сборка: Maven

## Архитектура
- `User`, `Account` — JPA-сущности. Тип связи: User (1) -> (N) Account.
- `users` , `accounts` - таблицы  БД на основе JPA сущностей, где `accounts` содержит FK `user_id`
- `UserService`, `AccountService` — бизнес-логика.
- `AccountProperties` - параметры из application.properties. Проверка при старте. 
- `HibernateConfiguration` - настройки для работы ORM Hibernate. SessionFactory как `@Bean`. 
- `TransactionHelper` - класс-обвязка для работы с транзакциями БД с поддержкой nested-вызовов.
- `OperationCommand` + `ConsoleOperationType` — обработка команд (Command pattern).
- `OperationsConsoleListener` — главный цикл приложения.
- `ConsoleInput` — единая точка чтения/валидации консольного ввода.

## Команды
- `USER_CREATE`
- `SHOW_ALL_USERS`
- `ACCOUNT_CREATE`
- `ACCOUNT_DEPOSIT`
- `ACCOUNT_WITHDRAW`
- `ACCOUNT_TRANSFER`
- `ACCOUNT_CLOSE`
- `EXIT`

## Настройки
Параметры по умолчанию и параметры подключения к БД: `src/main/resources/application.properties`
Подключение к БД: docker-compose.yml. Необходима установка Docker.

```properties
account.default-amount=500
account.transfer-commission=0.02

db.driver=org.postgresql.Driver
db.url=jdbc:postgresql://localhost:5432/bank
db.username=postgres
db.password=root
db.dialect=org.hibernate.dialect.PostgreSQLDialect

hibernate.hbm2ddl.auto=update
hibernate.show_sql=true
hibernate.format_sql=true
hibernate.current_session_context_class=thread
```
## Запуск
1. Запустить БД
```bash
   docker compose up -d
```   
2. Собрать проект:
```bash
mvn clean package
```
3. Запустить:
```bash

mvn exec:java -Dexec.mainClass="sorokin.java.course.Main"
```
Если `exec-maven-plugin` не настроен, можно запускать из IDE через класс `Main`.

5. После завершения работы остановка БД:
```bash
  docker compose down
```
в