# spaCEinvaders

Proyecto cliente-servidor para Tarea 4. El servidor está en Java, el cliente jugador/espectador está en C con Raylib y el control físico está en C para Raspberry Pi Pico 2 W.

## Control físico integrado

- GP14: botón de movimiento.
  - 1 toque: izquierda.
  - 2 toques rápidos: derecha.
- GP15: disparo.
- Comunicación: UART0 a 115200 baudios.
- Mensajes enviados por la Pico: `LEFT`, `RIGHT`, `SHOOT`.

## Ejecutar servidor Java

Desde la carpeta principal del proyecto, en PowerShell:

```powershell
javac -d core-server/out (Get-ChildItem -Recurse core-server/src/main/java -Filter *.java).FullName
java -cp core-server/out com.spaceinvaders.Launcher
```

## Compilar cliente C

Desde MSYS2 UCRT64:

```bash
cd player-client-c
make
```

Ejecutar jugador con teclado:

```bash
./bin/player-client.exe
```

Ejecutar jugador con control UART:

```bash
./bin/player-client.exe --serial COM5
```

Ejecutar espectador:

```bash
./bin/player-client.exe spectator
```

## Compilar firmware de Pico 2 W

Requiere Pico SDK configurado en `PICO_SDK_PATH`, CMake y Arm GNU Toolchain.

```bash
cd pico-control
mkdir build
cd build
cmake -G "Ninja" -DPICO_BOARD=pico2_w ..
ninja
```

Copie `spaceinvaders_pico_control.uf2` a la Pico en modo BOOTSEL.

Más detalles en `INSTRUCCIONES_EJECUCION_Y_CONTROL.txt`.
