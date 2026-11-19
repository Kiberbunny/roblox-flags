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
