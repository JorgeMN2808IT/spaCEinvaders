package com.spaceinvaders.patterns.observer;

/* La interfaz GameListener representa un oyente de eventos del juego */
public interface GameListener {

    void onGameEvent(GameEvent event);
}