#include <stdio.h>
#include "pico/stdlib.h"
#include "hardware/uart.h"
#include "control_constants.h"

typedef struct {
    uint pin;
    bool stablePressed;
    bool lastRawPressed;
    absolute_time_t lastRawChangeTime;
} ButtonState;

typedef struct {
    int tapCount;
    absolute_time_t firstTapTime;
} MovementTapState;

static void init_uart_control(void) {
    uart_init(UART_ID, UART_BAUD_RATE);
    gpio_set_function(UART_TX_PIN, GPIO_FUNC_UART);
    gpio_set_function(UART_RX_PIN, GPIO_FUNC_UART);
}

static void init_button(ButtonState *button, uint pin) {
    button->pin = pin;
    button->stablePressed = false;
    button->lastRawPressed = false;
    button->lastRawChangeTime = get_absolute_time();

    gpio_init(pin);
    gpio_set_dir(pin, GPIO_IN);
    gpio_pull_up(pin);
}

static bool read_button_raw_pressed(uint pin) {
    return gpio_get(pin) == 0;
}

static bool button_pressed_event(ButtonState *button) {
    bool rawPressed = read_button_raw_pressed(button->pin);
    absolute_time_t now = get_absolute_time();

    if (rawPressed != button->lastRawPressed) {
        button->lastRawPressed = rawPressed;
        button->lastRawChangeTime = now;
    }

    if (absolute_time_diff_us(button->lastRawChangeTime, now) >= DEBOUNCE_MS * 1000) {
        if (button->stablePressed != rawPressed) {
            button->stablePressed = rawPressed;
            if (button->stablePressed) {
                return true;
            }
        }
    }

    return false;
}

static void send_control_message(const char *message) {
    uart_puts(UART_ID, message);
    printf("UART -> %s", message);
}

static void handle_movement_tap(MovementTapState *movementState) {
    absolute_time_t now = get_absolute_time();

    if (movementState->tapCount == 0) {
        movementState->tapCount = 1;
        movementState->firstTapTime = now;
        return;
    }

    if (absolute_time_diff_us(movementState->firstTapTime, now) <= DOUBLE_TAP_WINDOW_MS * 1000) {
        send_control_message(CONTROL_MSG_RIGHT);
        movementState->tapCount = 0;
    } else {
        send_control_message(CONTROL_MSG_LEFT);
        movementState->tapCount = 1;
        movementState->firstTapTime = now;
    }
}

static void flush_single_tap_if_expired(MovementTapState *movementState) {
    absolute_time_t now = get_absolute_time();

    if (movementState->tapCount == 1 &&
        absolute_time_diff_us(movementState->firstTapTime, now) > DOUBLE_TAP_WINDOW_MS * 1000) {
        send_control_message(CONTROL_MSG_LEFT);
        movementState->tapCount = 0;
    }
}

int main(void) {
    ButtonState moveButton;
    ButtonState shootButton;
    MovementTapState movementState;

    stdio_init_all();
    init_uart_control();
    init_button(&moveButton, MOVE_BUTTON_PIN);
    init_button(&shootButton, SHOOT_BUTTON_PIN);

    movementState.tapCount = 0;
    movementState.firstTapTime = get_absolute_time();

    printf("Control spaCEinvaders listo. GP14 = movimiento, GP15 = disparo.\n");

    while (true) {
        if (button_pressed_event(&moveButton)) {
            handle_movement_tap(&movementState);
        }

        if (button_pressed_event(&shootButton)) {
            send_control_message(CONTROL_MSG_SHOOT);
        }

        flush_single_tap_if_expired(&movementState);
        sleep_ms(MAIN_LOOP_SLEEP_MS);
    }

    return 0;
}
