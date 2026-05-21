package com.spaceinvaders.protocol;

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