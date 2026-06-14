#include "raylib.h"
#include <string.h>

#include "window_renderer.h"
#include "../model/constants.h"

static int map_x(int worldX) {
    return GAME_AREA_X + ((worldX * GAME_AREA_WIDTH) / WORLD_WIDTH);
}

static int map_y(int worldY) {
    return GAME_AREA_Y + ((worldY * GAME_AREA_HEIGHT) / WORLD_HEIGHT);
}

static int get_footer_y() {
    return GAME_AREA_Y + GAME_AREA_HEIGHT + 12;
}

void init_game_window(int spectatorMode) {
    if (spectatorMode) {
        InitWindow(WINDOW_WIDTH, WINDOW_HEIGHT, "spaCEinvaders - Espectador");
    } else {
        InitWindow(WINDOW_WIDTH, WINDOW_HEIGHT, "spaCEinvaders - Cliente Jugador");
    }

    SetTargetFPS(60);
}

void close_game_window() {
    CloseWindow();
}

int should_close_game_window() {
    return WindowShouldClose();
}

int is_left_pressed() {
    return IsKeyPressed(KEY_A) || IsKeyPressed(KEY_LEFT);
}

int is_right_pressed() {
    return IsKeyPressed(KEY_D) || IsKeyPressed(KEY_RIGHT);
}

int is_shoot_pressed() {
    return IsKeyPressed(KEY_SPACE);
}

int is_exit_pressed() {
    return IsKeyPressed(KEY_ESCAPE);
}

int is_spawn_alien_pressed() {
    return IsKeyPressed(KEY_F1);
}

int is_spawn_ufo_pressed() {
    return IsKeyPressed(KEY_F2);
}

int is_set_speed_pressed() {
    return IsKeyPressed(KEY_F3);
}

int is_set_bunkers_pressed() {
    return IsKeyPressed(KEY_F4);
}

static void draw_header(const ClientGameState *state, int spectatorMode) {
    DrawRectangle(0, 0, WINDOW_WIDTH, 86, (Color){18, 24, 38, 255});

    DrawText("spaCEinvaders", 30, 15, 30, RAYWHITE);

    if (spectatorMode) {
        DrawText("Modo: ESPECTADOR", 30, 52, 18, GOLD);
    } else {
        DrawText("Modo: JUGADOR", 30, 52, 18, SKYBLUE);
    }

    DrawText(TextFormat("Score: %d", state->player.score), 300, 15, 22, RAYWHITE);
    DrawText(TextFormat("Vidas: %d", state->player.lives), 460, 15, 22, RAYWHITE);
    DrawText(TextFormat("Estado: %s", state->matchStatus), 590, 15, 22, RAYWHITE);

    DrawText(TextFormat("Jugadores: %d", state->playerCount), 300, 50, 18, LIGHTGRAY);
    DrawText(TextFormat("Aliens: %d", state->alienCount), 445, 50, 18, LIGHTGRAY);
    DrawText(TextFormat("Disparos: %d", state->projectileCount), 555, 50, 18, LIGHTGRAY);
    DrawText(TextFormat("Bunkers: %d", state->bunkerCount), 705, 50, 18, LIGHTGRAY);
    DrawText(TextFormat("OVNIs: %d", state->ufoCount), 840, 50, 18, LIGHTGRAY);
}

static void draw_controls(int spectatorMode) {
    int footerY = get_footer_y() + 24;

    if (spectatorMode) {
        DrawText("Modo espectador: observando partida en tiempo real | ESC Salir",
                 40,
                 footerY,
                 18,
                 DARKGRAY);
    } else {
        DrawText("A/Izq | D/Der | Espacio Disparar | F1 Alien | F2 OVNI | F3 Velocidad | F4 Bunkers | ESC Salir",
                 40,
                 footerY,
                 16,
                 DARKGRAY);
    }
}

static void draw_game_area() {
    DrawRectangle(GAME_AREA_X, GAME_AREA_Y, GAME_AREA_WIDTH, GAME_AREA_HEIGHT, (Color){5, 8, 18, 255});
    DrawRectangleLines(GAME_AREA_X, GAME_AREA_Y, GAME_AREA_WIDTH, GAME_AREA_HEIGHT, LIGHTGRAY);
}

/* =========================================================
   SPRITE PIXEL-ART GENERICO
   '1' = pixel de color principal
   '2' = pixel negro o detalle interno
   '0' = espacio vacío
   ========================================================= */
static void draw_pixel_sprite(
        int centerX,
        int centerY,
        const char *sprite[],
        int rowCount,
        int pixelSize,
        Color mainColor
) {
    int row;
    int col;
    int spriteWidth = (int)strlen(sprite[0]);
    int startX = centerX - ((spriteWidth * pixelSize) / 2);
    int startY = centerY - ((rowCount * pixelSize) / 2);

    for (row = 0; row < rowCount; row++) {
        for (col = 0; sprite[row][col] != '\0'; col++) {
            int drawX = startX + (col * pixelSize);
            int drawY = startY + (row * pixelSize);

            if (sprite[row][col] == '1') {
                DrawRectangle(drawX, drawY, pixelSize, pixelSize, mainColor);
            } else if (sprite[row][col] == '2') {
                DrawRectangle(drawX, drawY, pixelSize, pixelSize, BLACK);
            }
        }
    }
}

/* =========================================================
   NAVE DEL JUGADOR
   ========================================================= */
static void draw_player_ship_sprite(int centerX, int centerY, Color shipColor) {
    static const char *sprite[] = {
        "00000100000",
        "00001110000",
        "00011111000",
        "00111111100",
        "01111111110",
        "11111211111",
        "11111111111",
        "01110001110"
    };

    draw_pixel_sprite(centerX, centerY, sprite, 8, 4, shipColor);

    /* pequeña base/cañón */
    DrawRectangle(centerX - 3, centerY - 18, 6, 10, BLACK);
}

static void draw_players(const ClientGameState *state) {
    int index;

    for (index = 0; index < state->playerCount && index < MAX_PLAYERS; index++) {
        int x = map_x(state->players[index].x);
        int y = map_y(state->players[index].y);

        Color playerColor = SKYBLUE;

        if (state->players[index].id != state->player.id) {
            playerColor = GOLD;
        }

        draw_player_ship_sprite(x, y, playerColor);

        DrawText(
            TextFormat("P%d", state->players[index].id),
            x - 12,
            y + 22,
            16,
            RAYWHITE
        );
    }
}

/* =========================================================
   ALIENS
   ========================================================= */
static void draw_squid_alien(int x, int y) {
    static const char *sprite[] = {
        "00011000",
        "00111100",
        "01111110",
        "11211211",
        "11111111",
        "00100100",
        "01011010",
        "10000001"
    };

    draw_pixel_sprite(x, y, sprite, 8, 4, LIME);
}

static void draw_crab_alien(int x, int y) {
    static const char *sprite[] = {
        "00100000100",
        "00010001000",
        "00111111100",
        "01121112110",
        "11111111111",
        "10111111101",
        "10100000101",
        "00011011000"
    };

    draw_pixel_sprite(x, y, sprite, 8, 4, ORANGE);
}

static void draw_octopus_alien(int x, int y) {
    static const char *sprite[] = {
        "00011110000",
        "01111111100",
        "11111111110",
        "11211112110",
        "11111111110",
        "00011110000",
        "00100001000",
        "01000000100"
    };

    draw_pixel_sprite(x, y, sprite, 8, 4, VIOLET);
}

static void draw_unknown_alien(int x, int y) {
    DrawRectangleRounded(
        (Rectangle){x - 13, y - 10, 26, 20},
        0.35f,
        6,
        GREEN
    );

    DrawCircle(x - 6, y - 2, 2, BLACK);
    DrawCircle(x + 6, y - 2, 2, BLACK);
}

static void draw_aliens(const ClientGameState *state) {
    int index;

    for (index = 0; index < state->alienCount && index < MAX_ALIENS; index++) {
        int x = map_x(state->aliens[index].x);
        int y = map_y(state->aliens[index].y);

        if (strcmp(state->aliens[index].type, "SQUID") == 0) {
            draw_squid_alien(x, y);
        } else if (strcmp(state->aliens[index].type, "CRAB") == 0) {
            draw_crab_alien(x, y);
        } else if (strcmp(state->aliens[index].type, "OCTOPUS") == 0) {
            draw_octopus_alien(x, y);
        } else {
            draw_unknown_alien(x, y);
        }
    }
}

/* =========================================================
   PROYECTILES
   ========================================================= */
static void draw_projectiles(const ClientGameState *state) {
    int index;

    for (index = 0; index < state->projectileCount && index < MAX_PROJECTILES; index++) {
        int x = map_x(state->projectiles[index].x);
        int y = map_y(state->projectiles[index].y);

        if (strcmp(state->projectiles[index].owner, "PLAYER") == 0) {
            DrawRectangle(x - 2, y - 12, 4, 18, YELLOW);
            DrawCircle(x, y - 14, 4, GOLD);
        } else {
            DrawRectangle(x - 3, y - 6, 6, 16, RED);
            DrawCircle(x, y + 10, 5, MAROON);
        }
    }
}

/* =========================================================
   BUNKERS ESTILO SPACE INVADERS
   ========================================================= */
static void draw_bunker_shape(int centerX, int centerY, Color bunkerColor) {
    static const char *sprite[] = {
        "0001111111111000",
        "0011111111111100",
        "0111111111111110",
        "1111111111111111",
        "1111110011111111",
        "1111100000111111",
        "1111000000011111",
        "1111000000011111"
    };

    draw_pixel_sprite(centerX, centerY, sprite, 8, 4, bunkerColor);
}

static void draw_bunkers(const ClientGameState *state) {
    int index;

    for (index = 0; index < state->bunkerCount && index < MAX_BUNKERS; index++) {
        int x = map_x(state->bunkers[index].x);
        int y = map_y(state->bunkers[index].y);

        Color bunkerColor = GREEN;

        if (state->bunkers[index].health <= 30) {
            bunkerColor = RED;
        } else if (state->bunkers[index].health <= 70) {
            bunkerColor = YELLOW;
        }

        draw_bunker_shape(x, y, bunkerColor);

        DrawText(
            TextFormat("%d%%", state->bunkers[index].health),
            x - 16,
            y + 18,
            14,
            RAYWHITE
        );
    }
}

/* =========================================================
   OVNIS
   ========================================================= */
static void draw_ufos(const ClientGameState *state) {
    int index;

    for (index = 0; index < state->ufoCount && index < MAX_UFOS; index++) {
        int x = map_x(state->ufos[index].x);
        int y = map_y(state->ufos[index].y);

        DrawEllipse(x, y, 32, 12, RED);
        DrawCircle(x, y - 6, 10, MAROON);
        DrawText(TextFormat("+%d", state->ufos[index].points), x - 16, y + 18, 14, RAYWHITE);
    }
}

static void draw_legend() {
    int footerY = get_footer_y();

    DrawText("Leyenda: Azul=tu jugador | Amarillo=otro jugador | Verde=Calamar | Naranja=Cangrejo | Morado=Pulpo | Rojo=OVNI",
             40,
             footerY,
             15,
             DARKGRAY);
}

static void draw_game_over_overlay(const ClientGameState *state) {
    if (strcmp(state->matchStatus, "GAME_OVER") != 0) {
        return;
    }

    DrawRectangle(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT, (Color){0, 0, 0, 150});

    DrawRectangleRounded(
        (Rectangle){WINDOW_WIDTH / 2 - 220, WINDOW_HEIGHT / 2 - 90, 440, 180},
        0.2f,
        8,
        (Color){30, 30, 45, 245}
    );

    DrawText("GAME OVER", WINDOW_WIDTH / 2 - 105, WINDOW_HEIGHT / 2 - 50, 38, RED);
    DrawText(TextFormat("Puntaje final: %d", state->player.score),
             WINDOW_WIDTH / 2 - 95,
             WINDOW_HEIGHT / 2 + 5,
             22,
             RAYWHITE);
    DrawText("Presione ESC para salir",
             WINDOW_WIDTH / 2 - 105,
             WINDOW_HEIGHT / 2 + 42,
             18,
             LIGHTGRAY);
}

void render_game_window(const ClientGameState *state, int spectatorMode) {
    BeginDrawing();

    ClearBackground((Color){235, 238, 245, 255});

    draw_header(state, spectatorMode);
    draw_game_area();

    draw_ufos(state);
    draw_aliens(state);
    draw_projectiles(state);
    draw_bunkers(state);
    draw_players(state);

    draw_legend();
    draw_controls(spectatorMode);
    draw_game_over_overlay(state);

    EndDrawing();
}