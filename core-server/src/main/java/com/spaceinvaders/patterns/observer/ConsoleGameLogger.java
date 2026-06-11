package com.spaceinvaders.patterns.observer;
/* La clase ConsoleGameLogger representa un registrador de eventos del juego en la consola */
public class ConsoleGameLogger implements GameListener {

    @Override
    public void onGameEvent(GameEvent event) {
        System.out.println("[Evento Juego] "
                + event.getType()
                + " -> "
                + event.getDescription());
    }
}