package com.spaceinvaders.engine;

import com.spaceinvaders.domain.entity.AlienUnit;
import com.spaceinvaders.domain.entity.PlayerShip;
import com.spaceinvaders.domain.entity.UfoBonus;
/* La clase ScoreSystem representa el sistema de gestión de puntuación en el juego */
public class ScoreSystem {

    public void addAlienScore(PlayerShip player, AlienUnit alien) {
        if (player == null || alien == null) {
            return;
        }

        player.addScore(alien.getPoints());
    }

    public void addUfoScore(PlayerShip player, UfoBonus ufo) {
        if (player == null || ufo == null) {
            return;
        }

        player.addScore(ufo.getBonusPoints());
    }

    public void addBonus(PlayerShip player, int points) {
        if (player == null || points <= 0) {
            return;
        }

        player.addScore(points);
    }
}