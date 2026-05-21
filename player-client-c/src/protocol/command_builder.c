#include <stdio.h>
#include "command_builder.h"

void build_hello_command(char *buffer, int bufferSize, const char *role) {
    snprintf(buffer, bufferSize, "SPC|HELLO|role=%s\n", role);
}

void build_ping_command(char *buffer, int bufferSize) {
    snprintf(buffer, bufferSize, "SPC|PING\n");
}

void build_move_command(char *buffer, int bufferSize, int playerId, const char *direction) {
    snprintf(buffer, bufferSize, "SPC|MOVE|player=%d|dir=%s\n", playerId, direction);
}

void build_shot_command(char *buffer, int bufferSize, int playerId) {
    snprintf(buffer, bufferSize, "SPC|SHOT|player=%d\n", playerId);
}

void build_tick_command(char *buffer, int bufferSize) {
    snprintf(buffer, bufferSize, "SPC|TICK\n");
}

void build_spawn_alien_command(char *buffer, int bufferSize, int x, int y, const char *type) {
    snprintf(buffer, bufferSize, "SPC|SPAWN_ALIEN|x=%d|y=%d|type=%s\n", x, y, type);
}

void build_spawn_ufo_command(char *buffer, int bufferSize, int x, int points, const char *direction) {
    snprintf(buffer, bufferSize, "SPC|SPAWN_UFO|x=%d|points=%d|dir=%s\n", x, points, direction);
}

void build_set_speed_command(char *buffer, int bufferSize, int speed) {
    snprintf(buffer, bufferSize, "SPC|SET_SPEED|value=%d\n", speed);
}

void build_set_bunkers_command(char *buffer, int bufferSize, int health) {
    snprintf(buffer, bufferSize, "SPC|SET_BUNKERS|value=%d\n", health);
}

void build_disconnect_command(char *buffer, int bufferSize) {
    snprintf(buffer, bufferSize, "SPC|DISCONNECT\n");
}