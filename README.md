# Roblox Flags

Изменение **FastFlags** в мобильном Roblox — аналог Bloxstrap (ПК) /
Cordial (Linux) для Android.

## Как работает

Клиент Roblox при запуске читает внешний файл
`/data/local/tmp/ClientAppSettings.json` и применяет флаги из него.
Приложение пишет этот файл с привилегиями (root `su` или Shizuku) и
перезапускает Roblox.

## Оговорки

- Roblox чтит **только свой allowlist** флагов и может менять его —
  без гарантий.
- Это серая зона ToS. Используй на свой страх и риск.

## Сборка

CI собирает `apk-debug` автоматически (Actions → Build APK).

## Скачать / Установка

[![GitHub release](https://img.shields.io/github/v/release/Kiberbunny/roblox-flags?label=Latest%20Release&display_name=tag&include_prereleases=false)](https://github.com/Kiberbunny/roblox-flags/releases/tag/latest)
[![Download APK](https://img.shields.io/badge/Download-app--debug.apk-green?logo=android)](https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-debug.apk)

**Прямая ссылка на APK (без регистрации):**
- Debug: `https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-debug.apk`
- Release: `https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-release.apk`

Установи APK на телефон, дай права **root (Magisk/KernelSU)** или **Shizuku**.
