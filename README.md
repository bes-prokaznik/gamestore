# GameStore — дипломный проект

Интернет-магазин игровых консолей и игр: **Java + Spring MVC** (Spring Boot, Thymeleaf, Spring Data JPA, Spring Security, MySQL).

## Подготовка базы данных MySQL (данные сохраняются)

1. Установите MySQL 8 (подойдёт и MariaDB).
2. Создайте базу и пользователя — один раз, скриптом `src/main/resources/sql/init-database.sql`:

```sql
CREATE DATABASE IF NOT EXISTS gamestore CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. Настройте логин и пароль в `src/main/resources/application.properties`:

```
spring.datasource.username=root
spring.datasource.password=root
```

Всё. Таблицы создаёт Hibernate при первом запуске (`ddl-auto=update`), а демо-данные
(аккаунты, товары, акции, отзывы) добавляет `DataSeeder` **только один раз** — когда база
ещё пуста. Дальше все покупки, отзывы, добавленные товары и остатки на складе
сохраняются в MySQL и переживают перезапуски приложения.

## Как запустить

1. Установите JDK 17 и Maven (или откройте проект в IntelliJ IDEA).
2. В корне проекта выполните:

```
mvn spring-boot:run
```

3. Откройте в браузере: http://localhost:8080

Тестовые пользователи (создаются при первом запуске):

- Администратор: `admin@gamestore.ru` / `admin123`
- Покупатель: `user@example.ru` / `user123`

## Демо-режим без MySQL (необязательно)

Если показать проект нужно на машине без установленной MySQL, есть запасной
профиль H2 в памяти — данные при нём не сохраняются:

```
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

## Структура проекта

```
gamestore/
├── pom.xml                              — Maven-конфигурация
└── src/main/
    ├── java/ru/gamestore/
    │   ├── GameStoreApplication.java    — точка входа
    │   ├── config/
    │   │   ├── SecurityConfig.java      — авторизация и роли
    │   │   └── DataSeeder.java          — стартовое наполнение БД (один раз)
    │   ├── model/                       — сущности (JPA)
    │   │   ├── User, Product, Review, CartItem, Order, OrderItem, Promotion
    │   │   └── enums/                   — Platform, Category, Role, OrderStatus
    │   ├── repository/                  — Spring Data JPA (доступ к БД)
    │   ├── dto/                         — формы с валидацией (RegisterForm, ReviewForm, ProductForm)
    │   ├── service/                     — бизнес-логика (User, Product, Cart, Order, Review, Promotion)
    │   └── controller/                  — MVC-контроллеры
    └── resources/
        ├── application.properties       — настройки MySQL
        ├── application-h2.properties    — демо-профиль H2
        ├── sql/init-database.sql        — скрипт создания базы
        ├── templates/                   — HTML (Thymeleaf): фрагменты, каталог, товар, кабинет, админка
        └── static/                      — css/, js/, img/
```

## Что реализовано

- **Регистрация по почте** с валидацией, **авторизация** (почта + пароль, BCrypt, роли USER/ADMIN).
- **Личный кабинет**: история покупок, бонусный счёт, текущая покупка (корзина), начисление/списание бонусов.
- **Акции**: «Новый год» и «Хэллоуин», рекламный баннер сверху, скидка на товары-участники.
- **Оценка игр**: 1–5 звёзд с комментарием, поиск игры по названию, средний рейтинг товара.
- **Каталог**: платформы (заголовки) — Консоли / Игры / Карты оплаты (столбцы).
- **Фильтры**: возрастной рейтинг, жанр, язык, наличие в магазине (штук); **сортировка**: по алфавиту, по цене, по наличию.
- **Карточка товара**: карусель фото, описание, цена, бонусы, язык, возраст, жанр, наличие, отзывы, корзина, оплата.
- **Корзина и оплата**: изменение количества, списание бонусов, уменьшение остатков на складе.
- **Футер**: контакты, адрес, сайт, о компании.
- **CRUD** товаров и акций в админ-панели `/admin`, валидация всех форм.
- **Постоянная база данных MySQL**: товары, фото, история покупок и бонусы не сбрасываются.
