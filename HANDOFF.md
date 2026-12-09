# HANDOFF.md — Передача проекта RBFlags

## 1. Цель проекта
Лёгкий (1.6 МБ) опенсорс-редактор FastFlags для мобильного Roblox на Android (Kotlin + Jetpack Compose + Material 3) по принципу KISS, с поддержкой Root и Shizuku (EN/RU локализация).

## 2. Текущий этап
Версия `2.4` (`versionCode = 6`), `Build #158` в GitHub Actions успешен, подписанный релизный APK залит в тег `latest`.

## 3. Ключевые файлы проекта
`AndroidManifest.xml`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `.github/workflows/build.yml`, `MainActivity.kt`, `FlagsWriter.kt`, `FlagPrefs.kt`, `RootSupport.kt`, `PrivilegedShell.kt`, `ShizukuState.kt`, `ShizukuSupport.kt`, `values/strings.xml`, `values-ru/strings.xml`, `README.md`.

## 4. Что успешно реализовано и работает
- Постоянная релизная подпись через GitHub Secrets (`SIGNING_KEY`, `ALIAS`, `KEY_STORE_PASSWORD`, `KEY_PASSWORD`) для установки обновлений поверх старой версии.
- Работа с Shizuku (и форками) на Android 11–16 (включая Tecno HiOS) через `ShizukuProvider` с `INTERACT_ACROSS_USERS_FULL` и `Shizuku.newProcess`.
- 5 актуальных мобильных пресетов (без D3D11), реактивные пользовательские пресеты (`FlagPrefs.revision`), экспорт/импорт JSON, сброс в сток Roblox и компактный интерфейс Material 3.

## 5. Провальные подходы (НЕ ПОВТОРЯТЬ)
- НЕ менять `android:permission="android.permission.INTERACT_ACROSS_USERS_FULL"` у `ShizukuProvider` в `AndroidManifest.xml` (при `PERMISSION_GRANT_RUNTIME_PERMISSIONS` и при полном удалении провайдера Shizuku перестаёт передавать биндер).
- НЕ возвращать `ShellUserService.kt` / `IShellService.aidl` (удалены как лишний мёртвый код).
- НЕ использовать `secrets.*` в условии `if:` шагов в `.github/workflows/build.yml` (только внутри `env:`).
- НЕ использовать устаревший блок `lintOptions` в `app/build.gradle.kts` (используется современный `lint { ... }`).

## 6. Следующий шаг
Добавить скриншоты в `docs/screenshots/` и при необходимости развивать минорные фичи с сохранением принципа KISS.