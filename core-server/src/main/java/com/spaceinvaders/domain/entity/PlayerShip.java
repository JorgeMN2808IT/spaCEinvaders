package com.spaceinvaders.domain.entity;

import com.spaceinvaders.config.GameConfig;
import com.spaceinvaders.domain.state.Direction;
import com.spaceinvaders.domain.state.PlayerState;

/**
 * Representa el cañón o nave controlada por el jugador.
 *
 * En esta fase maneja posición, vidas y puntaje.
 */
public class PlayerShip implements Identifiable {

    private final int playerId;

    private int x;
    private int y;
    private int lives;
    private int score;

    public PlayerShip(int playerId) {
        this.playerId = playerId;
        this.x = GameConfig.INITIAL_PLAYER_X;
        this.y = GameConfig.PLAYER_Y;
        this.lives = GameConfig.INITIAL_LIVES;
        this.score = GameConfig.INITIAL_SCORE;
    }

    @Override
    public int getId() {
        return playerId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getLives() {
        return lives;
    }

    public int getScore() {
        return score;
    }

    public void move(Direction direction) {
        if (direction == Direction.LEFT) {
            moveLeft();
        } else if (direction == Direction.RIGHT) {
            moveRight();
        }
    }

    private void moveLeft() {
        x = x - GameConfig.PLAYER_MOVE_STEP;

        if (x < GameConfig.MIN_X) {
            x = GameConfig.MIN_X;
        }
    }

    private void moveRight() {
        x = x + GameConfig.PLAYER_MOVE_STEP;

        if (x > GameConfig.MAX_X) {
            x = GameConfig.MAX_X;
        }
    }


    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

 
    public void addLife() {
        lives++;
    }


    public void addScore(int points) {
        if (points > 0) {
            score += points;
        }
    }

    public PlayerState toState() {
        return new PlayerState(playerId, x, y, lives, score);
    }
}