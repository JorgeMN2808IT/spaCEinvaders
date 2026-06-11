package com.spaceinvaders.patterns.observer;

import com.spaceinvaders.collections.GameList;
/* La clase GameEventBus representa un bus de eventos del juego */
public class GameEventBus {

    private final GameList<GameListener> listeners;

    public GameEventBus() {
        this.listeners = new GameList<>();
    }

    public void register(GameListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void notify(GameEvent event) {
        listeners.forEach(listener -> listener.onGameEvent(event));
    }
}