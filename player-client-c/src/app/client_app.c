#include <stdio.h>
#include <string.h>
#include "raylib.h"

#include "client_app.h"
#include "../model/constants.h"
#include "../model/structs.h"
#include "../model/client_state.h"
#include "../net/socket_client.h"
#include "../protocol/command_builder.h"
#include "../protocol/state_decoder.h"
#include "../graphics/window_renderer.h"
#include "../control/serial_controller.h"

static int read_server_response(int socketFd, ClientGameState *gameState) {
    char response[BUFFER_SIZE];
    int bytesRead;

    bytesRead = receive_message_from_server(socketFd, response, BUFFER_SIZE);

    if (bytesRead <= 0) {
        return -1;
    }

    printf("[Servidor] %s\n", response);

    if (is_snapshot_message(response)) {
        decode_snapshot_message(response, gameState);
    }

    return 0;
}

static int send_command(int socketFd, const char *command) {
    return send_message_to_server(socketFd, command);
}

static int send_command_and_read_one_response(
        int socketFd,
        const char *command,
        ClientGameState *gameState
) {
    if (send_command(socketFd, command) != 0) {
        return -1;
    }

    return read_server_response(socketFd, gameState);
}

static int send_command_and_read_two_responses(
        int socketFd,
        const char *command,
        ClientGameState *gameState
) {
    if (send_command(socketFd, command) != 0) {
        return -1;
    }

    if (read_server_response(socketFd, gameState) != 0) {
        return -1;
    }

    return read_server_response(socketFd, gameState);
}

static int send_initial_hello(
        int socketFd,
        ClientGameState *gameState,
        int spectatorMode
) {
    char command[COMMAND_SIZE];
    const char *role = spectatorMode ? "SPECTATOR" : "PLAYER";

    build_hello_command(command, COMMAND_SIZE, role);

    return send_command_and_read_two_responses(socketFd, command, gameState);
}

static void process_player_input(
        int socketFd,
        ClientGameState *gameState,
        int *running,
        int spectatorMode,
        SerialController *serialController
) {
    char command[COMMAND_SIZE];

    if (is_exit_pressed()) {
        build_disconnect_command(command, COMMAND_SIZE);
        send_command_and_read_one_response(socketFd, command, gameState);
        *running = 0;
        return;
    }

    if (spectatorMode) {
        return;
    }

    ControlAction controlAction = serial_controller_poll(serialController);

    if (is_left_pressed() || controlAction == CONTROL_ACTION_LEFT) {
        build_move_command(command, COMMAND_SIZE, gameState->player.id, "LEFT");
        send_command_and_read_one_response(socketFd, command, gameState);
    }

    if (is_right_pressed() || controlAction == CONTROL_ACTION_RIGHT) {
        build_move_command(command, COMMAND_SIZE, gameState->player.id, "RIGHT");
        send_command_and_read_one_response(socketFd, command, gameState);
    }

    if (is_shoot_pressed() || controlAction == CONTROL_ACTION_SHOOT) {
        build_shot_command(command, COMMAND_SIZE, gameState->player.id);

        send_command_and_read_two_responses(socketFd, command, gameState);
    }
    if (is_spawn_alien_pressed()) {
        build_spawn_alien_command(command, COMMAND_SIZE, 50, 20, 1000);
        send_command_and_read_two_responses(socketFd, command, gameState);
    }

    if (is_spawn_ufo_pressed()) {
        build_spawn_ufo_command(command, COMMAND_SIZE, 0, 1500, "RIGHT");
        send_command_and_read_two_responses(socketFd, command, gameState);
    }

    if (is_set_speed_pressed()) {
        static int speed = 2;

        speed++;

        if (speed > 10) {
            speed = 2;
        }

        build_set_speed_command(command, COMMAND_SIZE, speed);
        send_command_and_read_two_responses(socketFd, command, gameState);
    }

    if (is_set_bunkers_pressed()) {
        static int bunkerIndex = 0;
        int bunkerValues[] = {100, 70, 40, 0};
        int health;

        health = bunkerValues[bunkerIndex];

        bunkerIndex++;

        if (bunkerIndex >= 4) {
            bunkerIndex = 0;
        }

        build_set_bunkers_command(command, COMMAND_SIZE, health);
        send_command_and_read_two_responses(socketFd, command, gameState);
    }
}

static void process_automatic_tick(
        int socketFd,
        ClientGameState *gameState,
        int spectatorMode
) {
    static double lastTickTime = 0.0;
    double currentTime = GetTime();
    char command[COMMAND_SIZE];

    if (currentTime - lastTickTime < 0.08) {
        return;
    }

    build_tick_command(command, COMMAND_SIZE);

    if (spectatorMode) {
        send_command_and_read_one_response(socketFd, command, gameState);
    } else {
        send_command_and_read_two_responses(socketFd, command, gameState);
    }

    lastTickTime = currentTime;
}
void run_client_app(int spectatorMode, const char *serialPortName) {
    ConnectionConfig config;
    PlayerClientState clientState;
    ClientGameState gameState;
    SerialController serialController;

    int running = 1;

    init_connection_config(&config);
    init_client_game_state(&gameState);
    serial_controller_init(&serialController);

    clientState.socketFd = connect_to_server(config);
    clientState.connected = clientState.socketFd >= 0;
    clientState.playerId = TEMP_PLAYER_ID;
    clientState.spectatorMode = spectatorMode;

    if (!clientState.connected) {
        printf("[Cliente C] No fue posible iniciar el cliente.\n");
        return;
    }

   #if ENABLE_PICO_CONTROL
    if (!spectatorMode) {
        const char *selectedSerialPort = serialPortName;

        if (selectedSerialPort == NULL) {
            selectedSerialPort = PICO_SERIAL_PORT;
        }

        if (serial_controller_open(&serialController, selectedSerialPort) != 0) {
            printf("[Control UART] El juego continuara con teclado. Revise el puerto indicado.\n");
        }
    }
#endif

    init_game_window(spectatorMode);

    if (read_server_response(clientState.socketFd, &gameState) != 0) {
        close_game_window();
        close_connection(clientState.socketFd);
        return;
    }

    if (send_initial_hello(clientState.socketFd, &gameState, spectatorMode) != 0) {
        close_game_window();
        close_connection(clientState.socketFd);
        return;
    }

    while (running && !should_close_game_window()) {
        process_player_input(
                clientState.socketFd,
                &gameState,
                &running,
                spectatorMode,
                &serialController
        );

        process_automatic_tick(
                clientState.socketFd,
                &gameState,
                spectatorMode
        );

        render_game_window(&gameState, spectatorMode);
    }

    close_game_window();

    serial_controller_close(&serialController);

    close_connection(clientState.socketFd);

    printf("[Cliente C] Cliente finalizado.\n");
}