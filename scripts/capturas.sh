#!/usr/bin/env bash
# Capturas de Clave en el emulador: entrada, lista y ficha, con la cuenta de capturas del servidor de prueba.
set -x
PKG=com.tobybuilds.clave
APK=$(ls out/*.apk | head -1)
mkdir -p shots

adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 5; done
sleep 15
adb shell wm size 720x1280 || true
adb shell wm density 320 || true
adb install -r "$APK" || exit 1
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1
sleep 35
adb exec-out screencap -p > shots/01-entrada.png

python3 scripts/ui_tap.py edittext 0 || exit 1
sleep 2
adb shell input text "$CLAVE_CAPTURE_EMAIL"
sleep 2
python3 scripts/ui_tap.py edittext 1 || true
sleep 2
adb shell input text "$CLAVE_CAPTURE_PASSWORD"
sleep 2
adb shell input keyevent 111 || true
sleep 3
adb exec-out screencap -p > shots/02-escrito.png

# Entrar: por el texto del boton y, si no aparece, con Enter.
python3 scripts/ui_tap.py text "Log in with master password" \
  || python3 scripts/ui_tap.py text "Iniciar sesión con contraseña maestra" \
  || adb shell input keyevent 66 || true
sleep 20
adb exec-out screencap -p > shots/03-entrando.png
sleep 25
adb exec-out screencap -p > shots/04-lista.png

# Abrir una ficha de las de prueba.
python3 scripts/ui_tap.py text "Correo Demo" || python3 scripts/ui_tap.py text "Correo" || true
sleep 20
adb exec-out screencap -p > shots/05-ficha.png
sleep 6
adb exec-out screencap -p > shots/06-ficha.png
ls -la shots
