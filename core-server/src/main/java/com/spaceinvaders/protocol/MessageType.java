package com.spaceinvaders.protocol;
/* La enumeración MessageType representa los diferentes tipos de mensajes del juego */
public enum MessageType {
    HELLO,
    PING,
    MOVE,
    SHOT,
    TICK,

    SPAWN_ALIEN,
    SPAWN_UFO,
    SET_SPEED,
    SET_BUNKERS,

    DISCONNECT,
    UNKNOWN
}