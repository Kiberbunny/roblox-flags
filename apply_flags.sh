#!/usr/bin/env bash
# Применяет флаги с ПК через adb.
# Сначала сохрани JSON в приложении кнопкой «Сохранить в Download»
# (появится /sdcard/Download/rbflags.json), затем запусти:
#   ./apply_flags.sh [серийник_устройства]
# Без аргумента берётся первое устройство из `adb devices`.

set -euo pipefail

SRC="/sdcard/Download/rbflags.json"
DST="/data/local/tmp/ClientAppSettings.json"
PKG="com.roblox.client"

if [ "${1:-}" != "" ]; then
    DEVICE="$1"
else
    DEVICE="$(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')"
fi

if [ -z "$DEVICE" ]; then
    echo "✗ Нет устройства в adb devices. Проверь подключение и отладку." >&2
    exit 1
fi

A="adb -s $DEVICE"

if ! $A shell "test -f $SRC" 2>/dev/null; then
    echo "✗ Нет файла $SRC. Сначала нажми «Сохранить в Download» в RBflags." >&2
    exit 1
fi

# Копирование выполняем от shell-пользователя через su/Shizuku не нужно:
# /data/local/tmp доступен adb-shell, поэтому cp идёт от его имени.
$A shell "cp $SRC $DST && chmod 644 $DST"
echo "✓ Скопировано в $DST"

$A shell "am force-stop $PKG"
echo "✓ $PKG перезапущен"
