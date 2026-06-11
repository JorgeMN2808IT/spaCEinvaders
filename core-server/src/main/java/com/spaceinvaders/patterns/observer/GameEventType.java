package com.spaceinvaders.patterns.observer;
/* La enumeración GameEventType representa los diferentes tipos de eventos del juego */
public enum GameEventType {
    PLAYER_REGISTERED,
    PLAYER_MOVED,
    PLAYER_SHOT,
    ALIEN_CREATED,
    UFO_CREATED,
    BUNKERS_UPDATED,
    SNAPSHOT_CREATED,
    GAME_UPDATED,
    ALIENS_CLEARED,
    GAME_OVER
}