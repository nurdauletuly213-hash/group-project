# Group Project

Android-приложение, разработанное на Kotlin с использованием Firebase Authentication и WebView.

## Возможности

- Регистрация пользователей
- Авторизация пользователей
- Выход из аккаунта
- Загрузка фотографий с камеры устройства
- Выбор изображений из галереи
- Интеграция WebView с HTML-интерфейсом
- Хранение данных пользователей через Firebase

## Используемые технологии

- Kotlin
- Android SDK
- WebView
- Firebase Authentication
- Firebase Realtime Database
- Gradle

## Структура проекта

```
group/
└── app/
    ├── src/main/java/
    ├── src/main/assets/
    ├── src/main/res/
    └── google-services.json
```

## Требования

- Android Studio Hedgehog или новее
- JDK 11
- Android SDK 34
- Gradle

## Установка и запуск

1. Клонировать репозиторий:

```bash
git clone https://github.com/nurdauletuly213-hash/group-project.git
```

2. Открыть проект в Android Studio.

3. Убедиться, что файл `google-services.json` находится в папке:

```
group/app/
```

4. Синхронизировать Gradle.

5. Запустить приложение на эмуляторе или Android-устройстве.

## Основной функционал

### Авторизация

Пользователь может:

- зарегистрировать новый аккаунт;
- войти в существующий аккаунт;
- выйти из системы.

Для авторизации используется Firebase Authentication.

### Работа с изображениями

Приложение позволяет:

- сделать фотографию через камеру;
- выбрать изображение из галереи;
- передать изображение в WebView через JavaScript Interface.

## Авторы

Проект выполнен в рамках групповой работы.

## Лицензия

Учебный проект.
