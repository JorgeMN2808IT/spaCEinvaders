package com.spaceinvaders.engine;

import com.spaceinvaders.collections.GameList;
import com.spaceinvaders.config.GameConfig;
import com.spaceinvaders.domain.entity.AlienUnit;
import com.spaceinvaders.domain.entity.Projectile;
import com.spaceinvaders.domain.entity.ProjectileOwner;
import com.spaceinvaders.patterns.factory.EntityFactory;

import java.util.Random;

/**
 * Sistema encargado de generar disparos enemigos.
 */
public class AlienShootingSystem {

    private final Random random;
    private long lastAlienShotMillis;

    public AlienShootingSystem() {
        this.random = new Random();
        this.lastAlienShotMillis = 0L;
    }

    public void tryAlienShoot(
            GameList<AlienUnit> aliens,
            GameList<Projectile> projectiles,
            EntityFactory entityFactory,
            int projectileId
    ) {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastAlienShotMillis < GameConfig.ALIEN_SHOOT_INTERVAL_MS) {
            return;
        }

        if (aliens.isEmpty()) {
            return;
        }

        int chance = random.nextInt(100);

        if (chance >= GameConfig.ALIEN_SHOOT_CHANCE_PERCENT) {
            lastAlienShotMillis = currentTime;
            return;
        }

        AlienUnit shooter = selectRandomActiveAlien(aliens);

        if (shooter == null) {
            return;
        }

        Projectile projectile = entityFactory.createProjectile(
                projectileId,
                ProjectileOwner.ALIEN,
                shooter.getX(),
                shooter.getY() + shooter.getHeight() + 2,
                GameConfig.ALIEN_PROJECTILE_SPEED
        );

        projectiles.add(projectile);
        lastAlienShotMillis = currentTime;
    }

    private AlienUnit selectRandomActiveAlien(GameList<AlienUnit> aliens) {
        int activeCount = 0;

        aliens.forEach(alien -> {
            /*
             * Conteo manual usando segundo recorrido abajo.
             */
        });

        for (int index = 0; index < aliens.size(); index++) {
            AlienUnit alien = aliens.get(index);

            if (alien.isActive()) {
                activeCount++;
            }
        }

        if (activeCount == 0) {
            return null;
        }

        int selected = random.nextInt(activeCount);
        int current = 0;

        for (int index = 0; index < aliens.size(); index++) {
            AlienUnit alien = aliens.get(index);

            if (!alien.isActive()) {
                continue;
            }

            if (current == selected) {
                return alien;
            }

            current++;
        }

        return null;
    }
}