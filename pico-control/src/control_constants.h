#ifndef CONTROL_CONSTANTS_H
#define CONTROL_CONSTANTS_H

#include "pico/stdlib.h"

#define UART_ID uart0
#define UART_BAUD_RATE 115200
#define UART_TX_PIN 0
#define UART_RX_PIN 1

#define MOVE_BUTTON_PIN 14
#define SHOOT_BUTTON_PIN 15

#define DEBOUNCE_MS 35
#define DOUBLE_TAP_WINDOW_MS 350
#define MAIN_LOOP_SLEEP_MS 5

#define CONTROL_MSG_LEFT "LEFT\n"
#define CONTROL_MSG_RIGHT "RIGHT\n"
#define CONTROL_MSG_SHOOT "SHOOT\n"

#endif
