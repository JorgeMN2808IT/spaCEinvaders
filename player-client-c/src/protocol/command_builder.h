#ifndef COMMAND_BUILDER_H
#define COMMAND_BUILDER_H

void build_hello_command(char *buffer, int bufferSize, const char *role);

void build_ping_command(char *buffer, int bufferSize);

void build_move_command(char *buffer, int bufferSize, int playerId, const char *direction);

void build_shot_command(char *buffer, int bufferSize, int playerId);

void build_tick_command(char *buffer, int bufferSize);

void build_spawn_alien_command(char *buffer, int bufferSize, int x, int y, const char *type);

void build_spawn_ufo_command(char *buffer, int bufferSize, int x, int points, const char *direction);

void build_set_speed_command(char *buffer, int bufferSize, int speed);

void build_set_bunkers_command(char *buffer, int bufferSize, int health);

void build_disconnect_command(char *buffer, int bufferSize);

#endif