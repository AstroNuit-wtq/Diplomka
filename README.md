# Diplomka 2.7.5 — Android + Raspberry Pi 4B

Единый репозиторий дипломного проекта. Репозиторий `ile_cradle` архивирован — вся разработка ведётся здесь.

## Версия 2.7.5 (motor-ui)

- **MotorEngine (VESC UART)** лежит в дереве репозитория (`app/src/main/cpp/motor_engine.*` и `raspberry_pi/`).
- Workflow **всегда** подкладывает свежий `motor_engine` поверх ZIP (option 3 overlay) и принудительно ставит version **2.7.5**.
- Кнопка **STOP** и `vision.stopSignal` должны вызывать `applyStopFlag`:
  - duty / current = 0 → машинка останавливается;
  - драйверы (Flipsky Mini Dual FSESC / 75100) **остаются под питанием и в состоянии arm**.
- Исправлен **оверлей кнопок** (`ImGui::NewLine` между рядами) — присутствует в полном исходном ZIP.
- Маршрутизация по-прежнему **«ближайший сосед»** на обеих платформах.

> **Примечание:** полный wiring `applyStopFlag` + NewLine в `main.cpp` находится в обновлённом `Diplomka_Native_CPP_Source.zip`. Пока в корне лежит предыдущий ZIP, сборка проходит, motor-класс компилируется, версия = 2.7.5, но вызовы STOP→моторы появятся после замены ZIP (или после заливки всех `kit_parts/p_*.b64`).

## Структура

- `app/` — Android NativeActivity, Camera2, ImGui, MotorEngine, classical vision.
- `raspberry_pi/` — отдельная сборка для Pi 4B (CSI, SDL2, OpenGL ES) + тот же MotorEngine.
- `docs/` — архитектура, статус, changelog.
- `tests/` — переносимые C++ тесты.
- `.github/workflows/build-astro-cpp.yml` — сборка APK arm64-v8a (с motor overlay).

## Сборка Android (GitHub Actions)

1. В корне должен быть `Diplomka_Native_CPP_Source.zip` (или `kit_parts/p_*.b64` для реконструкции).
2. Actions → **Build Diplomka Native C++ APK · 2.7.5** → Run workflow.
3. APK появится в Artifacts: `Diplomka-Android-2.7.5-arm64-v8a.apk`.

## Сборка Raspberry Pi

```bash
cd raspberry_pi
BUILD_JOBS=2 bash build_pi.sh
bash run_pi.sh
```

## Драйверы

VESC-совместимые ESC (Flipsky Mini Dual FSESC4.20, Flipsky 75100 и аналоги).
По умолчанию backend = Null (логирование). Для железа укажи UART (`/dev/ttyUSB0` / `/dev/ttyACM0`), `dualChannel=true` для одной Dual-платы.

## Лицензии сторонних компонентов

См. `THIRD_PARTY_NOTICES.md`.
