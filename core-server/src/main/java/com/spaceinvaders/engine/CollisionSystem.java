package com.spaceinvaders.engine;

import com.spaceinvaders.collections.GameList;
import com.spaceinvaders.config.GameConfig;
import com.spaceinvaders.domain.entity.AlienUnit;
import com.spaceinvaders.domain.entity.PlayerShip;
import com.spaceinvaders.domain.entity.Projectile;
import com.spaceinvaders.domain.entity.ProjectileOwner;
import com.spaceinvaders.domain.entity.ShieldBlock;
import com.spaceinvaders.domain.entity.UfoBonus;

/* La clase CollisionSystem representa el sistema de colisiones en el juego */
public class CollisionSystem {

    private final ScoreSystem scoreSystem;

    public CollisionSystem(ScoreSystem scoreSystem) {
        this.scoreSystem = scoreSystem;
    }

    public void processCollisions(
            GameList<PlayerShip> players,
            GameList<AlienUnit> aliens,
            GameList<Projectile> projectiles,
            GameList<ShieldBlock> bunkers,
            GameList<UfoBonus> ufos
    ) {
        processPlayerProjectiles(players, aliens, projectiles, bunkers, ufos);
        processAlienProjectiles(players, projectiles, bunkers);

        removeInactiveAliens(aliens);
        removeInactiveProjectiles(projectiles);
        removeInactiveBunkers(bunkers);
        removeInactiveUfos(ufos);
    }

    private void processPlayerProjectiles(
            GameList<PlayerShip> players,
            GameList<AlienUnit> aliens,
            GameList<Projectile> projectiles,
            GameList<ShieldBlock> bunkers,
            GameList<UfoBonus> ufos
    ) {
        projectiles.forEach(projectile -> {
            if (!projectile.isActive() || projectile.getOwner() != ProjectileOwner.PLAYER) {
                return;
            }

            PlayerShip scoringPlayer = findClosestPlayer(players, projectile.getX());

            AlienUnit alienHit = aliens.find(alien ->
                    alien.isActive() && projectile.collidesWith(alien)
            );

            if (alienHit != null) {
                alienHit.destroy();
                projectile.deactivate();

                if (scoringPlayer != null) {
                    scoreSystem.addAlienScore(scoringPlayer, alienHit);
                }

                return;
            }

            UfoBonus ufoHit = ufos.find(ufo ->
                    ufo.isActive() && projectile.collidesWith(ufo)
            );

            if (ufoHit != null) {
                ufoHit.deactivate();
                projectile.deactivate();

                if (scoringPlayer != null) {
                    scoreSystem.addUfoScore(scoringPlayer, ufoHit);
                }

                return;
            }

            ShieldBlock bunkerHit = bunkers.find(bunker ->
                    bunker.isActive() && projectile.collidesWith(bunker)
            );

            if (bunkerHit != null) {
                bunkerHit.applyDamage(GameConfig.BUNKER_DAMAGE_BY_PROJECTILE);
                projectile.deactivate();
            }
        });
    }

    private void processAlienProjectiles(
            GameList<PlayerShip> players,
            GameList<Projectile> projectiles,
            GameList<ShieldBlock> bunkers
    ) {
        projectiles.forEach(projectile -> {
            if (!projectile.isActive() || projectile.getOwner() != ProjectileOwner.ALIEN) {
                return;
            }

            ShieldBlock bunkerHit = bunkers.find(bunker ->
                    bunker.isActive() && projectile.collidesWith(bunker)
            );

            if (bunkerHit != null) {
                bunkerHit.applyDamage(GameConfig.BUNKER_DAMAGE_BY_PROJECTILE);
                projectile.deactivate();
                return;
            }

            PlayerShip playerHit = findPlayerHitByAlienShot(players, projectile);

            if (playerHit != null) {
                playerHit.loseLife();
                projectile.deactivate();
            }
        });
    }

    private PlayerShip findClosestPlayer(GameList<PlayerShip> players, int x) {
        PlayerShip closestPlayer = null;
        int bestDistance = Integer.MAX_VALUE;

        for (int index = 0; index < players.size(); index++) {
            PlayerShip player = players.get(index);
            int distance = Math.abs(player.getX() - x);

            if (distance < bestDistance) {
                bestDistance = distance;
                closestPlayer = player;
            }
        }

        return closestPlayer;
    }

    private PlayerShip findPlayerHitByAlienShot(GameList<PlayerShip> players, Projectile projectile) {
        for (int index = 0; index < players.size(); index++) {
            PlayerShip player = players.get(index);

            boolean sameColumn = Math.abs(projectile.getX() - player.getX()) <= GameConfig.ALIEN_SHOOT_PROXIMITY_X;
            boolean reachedPlayer = projectile.getY() >= player.getY() - 3;

            if (sameColumn && reachedPlayer && player.getLives() > 0) {
                return player;
            }
        }

        return null;
    }

    private void removeInactiveAliens(GameList<AlienUnit> aliens) {
        boolean removed;

        do {
            removed = aliens.remove(alien -> !alien.isActive());
        } while (removed);
    }

    private void removeInactiveProjectiles(GameList<Projectile> projectiles) {
        boolean removed;

        do {
            removed = projectiles.remove(projectile -> !projectile.isActive());
        } while (removed);
    }

    private void removeInactiveBunkers(GameList<ShieldBlock> bunkers) {
        boolean removed;

        do {
            removed = bunkers.remove(bunker -> !bunker.isActive());
        } while (removed);
    }

    private void removeInactiveUfos(GameList<UfoBonus> ufos) {
        boolean removed;

        do {
            removed = ufos.remove(ufo -> !ufo.isActive());
        } while (removed);
    }
}