#!/usr/bin/env bash
# Capturas de Clave en el emulador: entrada, lista y ficha, con la cuenta de capturas del servidor de prueba.
set -x
PKG=${CLAVE_PKG:-com.tobybuilds.clave}
APK=$(ls out/*.apk | head -1)
mkdir -p shots

adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 5; done
sleep 15
adb shell wm size 720x1632 || true  # misma resolucion que el telefono de Toby
adb shell wm density 320 || true
# Clave: modo oscuro, para comparar con el video de Proton.
adb shell cmd uimode night yes || true
adb shell settings put secure ui_night_mode 2 || true
adb shell cmd uimode night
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

entrar() {
  python3 scripts/ui_tap.py text "Log in with master password" \
    || python3 scripts/ui_tap.py text "Iniciar sesión con contraseña maestra" \
    || adb shell input keyevent 66 || true
  sleep 20
}

escribir() {
  python3 scripts/ui_tap.py edittext 0 || return 1
  sleep 2
  adb shell input text "$CLAVE_CAPTURE_EMAIL"
  sleep 3
  python3 scripts/ui_tap.py edittext 1 || true
  sleep 3
  adb shell input text "$CLAVE_CAPTURE_PASSWORD"
  sleep 3
  adb shell input keyevent 111 || true
  sleep 3
}

entrar
adb exec-out screencap -p > shots/03-entrando.png
sleep 20

# Clave: tema oscuro desde los ajustes de la app (Ajustes > Apariencia > Tema > Oscuro),
# porque el modo noche del emulador no lo toma.
python3 scripts/ui_tap.py text "Settings" || true
sleep 6
python3 scripts/ui_tap.py text "Appearance" || true
sleep 5
python3 scripts/ui_tap.py text "Theme" || true
sleep 5
python3 scripts/ui_tap.py text "Dark" || true
sleep 5
adb exec-out screencap -p > shots/03b-ajustes.png
adb shell input keyevent 4 || true
sleep 2
adb shell input keyevent 4 || true
sleep 3
# Volver a Elementos tocando el primer icono de la barra (1 de 5, barra de 56 dp).
adb shell input tap 72 1576 || true
sleep 8
adb exec-out screencap -p > shots/04-lista.png

# El cajon lateral con las bovedas.
python3 scripts/ui_tap.py text "Bóvedas" || python3 scripts/ui_tap.py xy "56,132" || true
sleep 8
adb exec-out screencap -p > shots/04b-cajon.png
adb shell uiautomator dump /sdcard/cajon.xml || true
adb shell cat /sdcard/cajon.xml > shots/cajon-ui.xml || true
adb shell input keyevent 4 || true
sleep 4
adb exec-out screencap -p > shots/04c-lista-tras-cajon.png

# Si el servidor dijo que no, se reintenta una vez desde cero.
if python3 scripts/ui_tap.py text "Okay" ; then
  sleep 2
  adb shell am force-stop "$PKG"
  sleep 3
  adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1
  sleep 30
  escribir
  adb exec-out screencap -p > shots/05-reintento.png
  entrar
  sleep 25
  adb exec-out screencap -p > shots/04-lista.png
fi

# Abrir una ficha de las de prueba.
python3 scripts/ui_tap.py text "Correo Demo" || python3 scripts/ui_tap.py text "Correo" || true
sleep 20
adb exec-out screencap -p > shots/05-ficha.png
sleep 6
adb exec-out screencap -p > shots/06-ficha.png

# El icono de la ficha: probar por testTag y, si no aparece, por coordenadas del header
# (margen 16 dp + centro de los 60 dp del icono, debajo de la barra de arriba).
adb shell uiautomator dump /sdcard/ficha.xml || true
adb shell cat /sdcard/ficha.xml > shots/ficha-ui.xml || true
python3 scripts/ui_tap.py resid "LoginItemNameIcon" \
  || python3 scripts/ui_tap.py xy "92,236" || true
sleep 8
adb exec-out screencap -p > shots/07-selector.png
adb shell uiautomator dump /sdcard/sheet.xml || true
adb shell cat /sdcard/sheet.xml > shots/selector-ui.xml || true
sleep 4
adb exec-out screencap -p > shots/08-selector.png

# La hoja de tipos del "+" (boton central de la barra de abajo).
adb shell input keyevent 4 || true
sleep 3
adb shell input keyevent 4 || true
sleep 4
adb shell input tap 360 1576 || true
sleep 8
adb exec-out screencap -p > shots/09-hoja-tipos.png
adb shell uiautomator dump /sdcard/hoja.xml || true
adb shell cat /sdcard/hoja.xml > shots/hoja-ui.xml || true

# La hoja "Mas", desde la fila del final.
python3 scripts/ui_tap.py text "Más" || true
sleep 7
adb exec-out screencap -p > shots/09b-hoja-mas.png

# El cajon con los iconos nuevos, crear boveda y editar boveda.
adb shell input keyevent 4 || true
sleep 3
python3 scripts/ui_tap.py text "Bóvedas" || true
sleep 7
adb exec-out screencap -p > shots/10-cajon-iconos.png
python3 scripts/ui_tap.py text "Nueva bóveda" || true
sleep 6
adb exec-out screencap -p > shots/11-crear-boveda.png
adb shell input keyevent 4 || true
sleep 3
python3 scripts/ui_tap.py text "Opciones de la bóveda" || true
sleep 4
adb exec-out screencap -p > shots/12-menu-boveda.png
python3 scripts/ui_tap.py text "Editar bóveda" || true
sleep 7
adb exec-out screencap -p > shots/13-editar-boveda.png
# Generador -> Alias de correo reenviado -> SimpleLogin: la propuesta NO debe crear el alias.
adb shell input keyevent 4 || true
sleep 3
adb shell input keyevent 4 || true
sleep 3
python3 scripts/ui_tap.py text "Generador" || adb shell input tap 504 1576 || true
sleep 8
adb exec-out screencap -p > shots/20-generador.png
adb shell uiautomator dump /sdcard/gen.xml || true
adb shell cat /sdcard/gen.xml > shots/generador-ui.xml || true
python3 scripts/ui_tap.py text "Nombre de usuario" || true
sleep 5
adb exec-out screencap -p > shots/21-usuario.png
python3 scripts/ui_tap.py text "Alias de correo reenviado" || true
sleep 6
adb exec-out screencap -p > shots/22-alias.png
python3 scripts/ui_tap.py text "Servicio" || true
sleep 4
python3 scripts/ui_tap.py text "SimpleLogin" || true
sleep 6
adb exec-out screencap -p > shots/23-simplelogin.png
if [ -n "$CLAVE_CAPTURE_SL_KEY" ]; then
  python3 scripts/ui_tap.py edittext 0 || true
  sleep 2
  adb shell input text "$CLAVE_CAPTURE_SL_KEY"
  sleep 3
  adb shell input keyevent 111 || true
  sleep 8
  adb exec-out screencap -p > shots/24-contador.png
fi
python3 scripts/ui_tap.py resid "RegenerateValueButton" || true
sleep 10
adb exec-out screencap -p > shots/25-propuesta.png
adb shell uiautomator dump /sdcard/prop.xml || true
adb shell cat /sdcard/prop.xml > shots/propuesta-ui.xml || true

ls -la shots
