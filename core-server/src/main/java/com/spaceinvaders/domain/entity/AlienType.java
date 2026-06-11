package com.spaceinvaders.domain.entity;
/* Enumeración que representa los diferentes tipos de aliens en el juego */
public enum AlienType {

    SQUID(10),
    CRAB(20),
    OCTOPUS(40);

    private final int points;

    AlienType(int points) {
        this.points = points;
    }

    public int getPoints() {
        return points;
    }
}