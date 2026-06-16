#include "serial_controller.h"

#include <stdio.h>
#include <string.h>

#include "../model/constants.h"

#ifdef _WIN32
#include <windows.h>
#endif

static void build_windows_port_name(const char *portName, char *output, int outputSize) {
#ifdef _WIN32
    if (strncmp(portName, "\\\\.\\", 4) == 0) {
        snprintf(output, outputSize, "%s", portName);
    } else {
        snprintf(output, outputSize, "\\\\.\\%s", portName);
    }
#else
    snprintf(output, outputSize, "%s", portName);
#endif
}

void serial_controller_init(SerialController *controller) {
    if (controller == NULL) {
        return;
    }

    controller->connected = 0;
    controller->handle = NULL;
    controller->lineLength = 0;
    controller->lineBuffer[0] = '\0';
}

int serial_controller_open(SerialController *controller, const char *portName) {
    if (controller == NULL || portName == NULL) {
        return -1;
    }

#ifdef _WIN32
    char windowsPortName[64];
    HANDLE serialHandle;
    DCB dcbSerialParams;
    COMMTIMEOUTS timeouts;

    build_windows_port_name(portName, windowsPortName, sizeof(windowsPortName));

    serialHandle = CreateFileA(
            windowsPortName,
            GENERIC_READ,
            0,
            NULL,
            OPEN_EXISTING,
            0,
            NULL
    );

    if (serialHandle == INVALID_HANDLE_VALUE) {
        printf("[Control UART] No se pudo abrir el puerto %s\n", windowsPortName);
        controller->connected = 0;
        controller->handle = NULL;
        return -1;
    }

    memset(&dcbSerialParams, 0, sizeof(dcbSerialParams));
    dcbSerialParams.DCBlength = sizeof(dcbSerialParams);

    if (!GetCommState(serialHandle, &dcbSerialParams)) {
        printf("[Control UART] No se pudo leer la configuracion del puerto.\n");
        CloseHandle(serialHandle);
        controller->connected = 0;
        controller->handle = NULL;
        return -1;
    }

    dcbSerialParams.BaudRate = PICO_SERIAL_BAUD_RATE;
    dcbSerialParams.ByteSize = 8;
    dcbSerialParams.StopBits = ONESTOPBIT;
    dcbSerialParams.Parity = NOPARITY;

    if (!SetCommState(serialHandle, &dcbSerialParams)) {
        printf("[Control UART] No se pudo configurar el puerto.\n");
        CloseHandle(serialHandle);
        controller->connected = 0;
        controller->handle = NULL;
        return -1;
    }

    memset(&timeouts, 0, sizeof(timeouts));
    timeouts.ReadIntervalTimeout = 1;
    timeouts.ReadTotalTimeoutConstant = 1;
    timeouts.ReadTotalTimeoutMultiplier = 1;

    if (!SetCommTimeouts(serialHandle, &timeouts)) {
        printf("[Control UART] No se pudieron configurar los tiempos de lectura.\n");
        CloseHandle(serialHandle);
        controller->connected = 0;
        controller->handle = NULL;
        return -1;
    }

    controller->connected = 1;
    controller->handle = serialHandle;
    controller->lineLength = 0;
    controller->lineBuffer[0] = '\0';

    printf("[Control UART] Conectado en %s a %d baudios.\n",
           windowsPortName,
           PICO_SERIAL_BAUD_RATE);

    return 0;
#else
    printf("[Control UART] Lectura serial no implementada para este sistema.\n");
    return -1;
#endif
}

static ControlAction parse_serial_line(const char *line) {
    if (line == NULL) {
        return CONTROL_ACTION_NONE;
    }

    /*
       Se usa strstr para aceptar tanto:
       LEFT
       RIGHT
       SHOOT

       como mensajes de depuracion tipo:
       UART -> LEFT
    */

    if (strstr(line, "LEFT") != NULL) {
        return CONTROL_ACTION_LEFT;
    }

    if (strstr(line, "RIGHT") != NULL) {
        return CONTROL_ACTION_RIGHT;
    }

    if (strstr(line, "SHOOT") != NULL) {
        return CONTROL_ACTION_SHOOT;
    }

    return CONTROL_ACTION_NONE;
}

ControlAction serial_controller_poll(SerialController *controller) {
    if (controller == NULL || !controller->connected || controller->handle == NULL) {
        return CONTROL_ACTION_NONE;
    }

#ifdef _WIN32
    char currentChar;
    DWORD bytesRead = 0;

    while (ReadFile((HANDLE)controller->handle, &currentChar, 1, &bytesRead, NULL) && bytesRead > 0) {
        if (currentChar == '\r') {
            continue;
        }

        if (currentChar == '\n') {
            controller->lineBuffer[controller->lineLength] = '\0';

            if (controller->lineLength > 0) {
                ControlAction action = parse_serial_line(controller->lineBuffer);

                controller->lineLength = 0;
                controller->lineBuffer[0] = '\0';

                if (action != CONTROL_ACTION_NONE) {
                    return action;
                }
            }

            controller->lineLength = 0;
            controller->lineBuffer[0] = '\0';
        } else {
            if (controller->lineLength < (int)sizeof(controller->lineBuffer) - 1) {
                controller->lineBuffer[controller->lineLength] = currentChar;
                controller->lineLength++;
            } else {
                controller->lineLength = 0;
                controller->lineBuffer[0] = '\0';
            }
        }
    }
#endif

    return CONTROL_ACTION_NONE;
}

void serial_controller_close(SerialController *controller) {
    if (controller == NULL) {
        return;
    }

#ifdef _WIN32
    if (controller->handle != NULL) {
        CloseHandle((HANDLE)controller->handle);
    }
#endif

    controller->connected = 0;
    controller->handle = NULL;
    controller->lineLength = 0;
    controller->lineBuffer[0] = '\0';
}