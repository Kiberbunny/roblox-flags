<p align="center">
  <img src="icon.svg" alt="RBFlags logo" width="160" height="160">
</p>

<h1 align="center">RBFlags</h1>

<p align="center">
  <b>FastFlags-менеджер для мобильного Roblox</b> — аналог <a href="https://bloxstrap.com/">Bloxstrap</a> (Windows) / <a href="https://github.com/Cordial-Creator/Cordial">Cordial</a> (Linux) на Android.
</p>

<p align="center">
  <a href="https://github.com/Kiberbunny/roblox-flags/releases/tag/latest">
    <img alt="GitHub release" src="https://img.shields.io/github/v/release/Kiberbunny/roblox-flags?label=Latest%20Release&display_name=tag&include_prereleases=false&color=0B7A1E">
  </a>
  <a href="https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-release.apk">
    <img alt="Download Release APK" src="https://img.shields.io/badge/Download-app--release.apk-0B7A1E?logo=android&logoColor=white">
  </a>
  <a href="https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-debug.apk">
    <img alt="Download Debug APK" src="https://img.shields.io/badge/Download-app--debug.apk-4ADE50?logo=android&logoColor=white">
  </a>
  <img alt="minSdk" src="https://img.shields.io/badge/minSdk-26%20(Android%208.0)-green">
  <img alt="License" src="https://img.shields.io/badge/license-MIT-blue">
</p>

---

## 🎮 Что это?

RBFlags пишет `/data/local/tmp/ClientAppSettings.json` — файл, который читает Roblox при запуске — и перезапускает клиент.  
Для записи нужны привилегии: **Root (Magisk / KernelSU / APatch)** или **Shizuku (без Root, Android 11+)**.

> ⚠ **Важно:** Roblox применяет только свой **allowlist** флагов. Список может меняться — гарантий нет.  
> Это серая зона ToS. Используй на свой страх и риск.

---

## 📥 Скачать / Установка

| Вариант | Ссылка | Размер | Примечание |
|---------|--------|--------|------------|
| **Release (рекомендуемый)** | [`app-release.apk`](https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-release.apk) | ~1.6 MB | Минифицирован, оптимизирован, подписан релизным ключом (поддерживает обновления поверх старой версии) |
| **Debug** | [`app-debug.apk`](https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-debug.apk) | ~9.8 MB | Полные символы, для отладки |

**Прямые ссылки (без регистрации):**
- Release: `https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-release.apk`
- Debug: `https://github.com/Kiberbunny/roblox-flags/releases/download/latest/app-debug.apk`

### Установка
1. Скачай APK → установи на телефон.
2. Открой приложение → выбери способ прав:
   - **Root**: нажми «Выдать рут» → подтверди в Magisk/KernelSU.
   - **Shizuku (без Root)**: установи [Shizuku](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) → в приложении нажми «Запросить разрешение» → подтверди в Shizuku.
3. Выбери пресет или вставь свой JSON → «Применить и перезапустить Roblox».

> 💡 **Tecno / Infinix / Itel (Transsion):** Shizuku может убить приложение при запросе.  
> Используй ADB: `adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh`

---

## ⚡ Пресеты (встроенные)

| Название | Описание | Ключевые флаги |
|----------|----------|----------------|
| **Boost FPS** | 120 FPS + оптимизации для мобильных: OpenGLES3, отключение теней/пост-эффектов/блума/DoF, отключение MSAA/теней, минимальное качество текстур/травы | `DFIntTaskSchedulerTargetFps=120`, `FFlagDebugGraphicsPreferOpenGLES3=true`, `FFlagDisablePostFx=true`, `FFlagDisableShadows=true`, `FFlagDisableGlobalShadows=true`, `FFlagDisableBloom=true`, `FFlagDisableDepthOfField=true`, `FIntDebugForceMSAASamples=0`, `FIntRenderShadowIntensity=0`, `DFFlagTextureQualityOverrideEnabled=true`, `DFIntTextureQualityOverride=0`, `DFIntDebugFRMQualityLevelOverride=1`, `DFIntCSGLevelOfDetailSwitchingDistance=100`, `FIntFRMMaxGrassDistance=0`, `FIntFRMMinGrassDistance=0` |
| **120 FPS + оптимизации** | 120 FPS + оптимизации для мобильных: OpenGLES3, отключение теней/пост-эффектов/блума/DoF, отключение MSAA/теней, минимальное качество текстур/травы | `DFIntTaskSchedulerTargetFps=120`, `FFlagDebugGraphicsPreferOpenGLES3=true`, `FFlagDisablePostFx=true`, `FFlagDisableShadows=true`, `FFlagDisableGlobalShadows=true`, `FFlagDisableBloom=true`, `FFlagDisableDepthOfField=true`, `FIntDebugForceMSAASamples=0`, `FIntRenderShadowIntensity=0`, `DFFlagTextureQualityOverrideEnabled=true`, `DFIntTextureQualityOverride=0`, `DFIntDebugFRMQualityLevelOverride=1`, `DFIntCSGLevelOfDetailSwitchingDistance=100`, `FIntFRMMaxGrassDistance=0`, `FIntFRMMinGrassDistance=0` |
| **FPS 120** | Только снятие ограничения FPS на 120 | `DFIntTaskSchedulerTargetFps=120` |
| **FPS 60** | Фиксация 60 FPS (для стабильности) | `DFIntTaskSchedulerTargetFps=60` |
| **PC Graphics** | Максимальное качество: Vulkan, Future Is Bright Phase 3, MSAA 2×, тени, трава, качество текстур 3/3 | `FFlagDebugGraphicsPreferVulkan=true`, `FFlagDebugForceFutureIsBrightPhase3=true`, `FFlagFutureIsBrightPhase3Vulkan=true`, `DFIntDebugFRMQualityLevelOverride=21`, `DFFlagTextureQualityOverrideEnabled=true`, `DFIntTextureQualityOverride=3`, `FIntDebugForceMSAASamples=2`, `DFFlagDisableDPIScale=true`, `FIntFRMMaxGrassDistance=200`, `FIntFRMMinGrassDistance=50`, `FIntRenderShadowIntensity=100`, `FFlagFastGPULightCulling3=true`, `FFlagCommitToGraphicsQualityFix=true`, `FFlagFixGraphicsQuality=true` |

> 💡 **Свои пресеты:** введи JSON → имя → «Сохранить». Они появятся в «Мои пресеты» и доступны для экспорта/импорта (JSON-файл).

---

## 📱 Скриншоты

| Главный экран | Пресеты | Shizuku / Root |
|:---:|:---:|:---:|
| ![Main](docs/screenshots/main.png) | ![Presets](docs/screenshots/presets.png) | ![Shizuku](docs/screenshots/shizuku.png) |

> *Папка для скриншотов: `docs/screenshots/` — добавь свои PNG туда.*

---

## 🛠 Как работает (технически)

1. **Файл настроек**: Roblox читает `/data/local/tmp/ClientAppSettings.json` при каждом запуске.
2. **Запись**: приложение выполняет `printf '<json>' > /data/local/tmp/ClientAppSettings.json` через:
   - **Root** — `su -c "..."` (Magisk / KernelSU / APatch)
   - **Shizuku** — `rikka.shizuku.Shizuku.newProcess(["sh","-c", cmd])` (без Root, Android 11+)
3. **Перезапуск**: `am force-stop com.roblox.client`
4. **Пресеты**: встроенные (5 шт.) + пользовательские (SharedPreferences) + экспорт/импорт JSON.

---

## 💬 Сообщество и предложения

- **Telegram**: [@QRCor](https://t.me/QRCor) — идеи, баг-репорты, обсуждение флагов
- **Issues**: [GitHub Issues](https://github.com/Kiberbunny/roblox-flags/issues) — баги и фичи

---

## 📄 Лицензия

**MIT License** — см. [`LICENSE`](LICENSE)  
© 2026 Kiberbunny

---

<p align="center">
  <sub>RBFlags — неофициальный инструмент. Не аффилирован с Roblox Corporation.</sub>
</p>