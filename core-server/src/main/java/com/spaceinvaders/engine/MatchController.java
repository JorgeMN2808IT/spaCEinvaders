package com.spaceinvaders.engine;

import com.spaceinvaders.collections.GameList;
import com.spaceinvaders.config.GameConfig;
import com.spaceinvaders.domain.entity.AlienType;
import com.spaceinvaders.domain.entity.AlienUnit;
import com.spaceinvaders.domain.entity.PlayerShip;
import com.spaceinvaders.domain.entity.Projectile;
import com.spaceinvaders.domain.entity.ProjectileOwner;
import com.spaceinvaders.domain.entity.ShieldBlock;
import com.spaceinvaders.domain.entity.UfoBonus;
import com.spaceinvaders.domain.state.AlienState;
import com.spaceinvaders.domain.state.BunkerState;
import com.spaceinvaders.domain.state.Direction;
import com.spaceinvaders.domain.state.GameSnapshot;
import com.spaceinvaders.domain.state.MatchStatus;
import com.spaceinvaders.domain.state.PlayerState;
import com.spaceinvaders.domain.state.ProjectileState;
import com.spaceinvaders.domain.state.UfoState;
import com.spaceinvaders.patterns.factory.DefaultEntityFactory;
import com.spaceinvaders.patterns.factory.EntityFactory;
import com.spaceinvaders.patterns.observer.ConsoleGameLogger;
import com.spaceinvaders.patterns.observer.GameEvent;
import com.spaceinvaders.patterns.observer.GameEventBus;
import com.spaceinvaders.patterns.observer.GameEventType;
/* La clase MatchController representa el controlador principal de la partida en el juego */
public class MatchController {

    private final GameList<PlayerShip> players;
    private final GameList<AlienUnit> aliens;
    private final GameList<Projectile> projectiles;
    private final GameList<ShieldBlock> bunkers;
    private final GameList<UfoBonus> ufos;

    private final EntityFactory entityFactory;
    private final GameEventBus eventBus;

    private final ProjectileSystem projectileSystem;
    private final AlienMovementSystem alienMovementSystem;
    private final AlienShootingSystem alienShootingSystem;
    private final ScoreSystem scoreSystem;
    private final CollisionSystem collisionSystem;

    private MatchStatus matchStatus;
    private int nextEntityId;
    private long lastGameUpdateMillis;

    public MatchController() {
        this.players = new GameList<>();
        this.aliens = new GameList<>();
        this.projectiles = new GameList<>();
        this.bunkers = new GameList<>();
        this.ufos = new GameList<>();

        this.entityFactory = new DefaultEntityFactory();
        this.eventBus = new GameEventBus();
        this.eventBus.register(new ConsoleGameLogger());

        this.projectileSystem = new ProjectileSystem();
        this.alienMovementSystem = new AlienMovementSystem();
        this.alienShootingSystem = new AlienShootingSystem();
        this.scoreSystem = new ScoreSystem();
        this.collisionSystem = new CollisionSystem(scoreSystem);

        this.matchStatus = MatchStatus.IN_GAMING;
        this.nextEntityId = 1;
        this.lastGameUpdateMillis = 0L;

        createInitialBunkers();
        createInitialAlienWave();
    }

    public synchronized void registerPlayer(int playerId) {
        PlayerShip existingPlayer = findPlayerById(playerId);

        if (existingPlayer == null) {
            players.add(new PlayerShip(playerId));

            eventBus.notify(new GameEvent(
                    GameEventType.PLAYER_REGISTERED,
                    "Jugador registrado con id " + playerId
            ));
        }
    }

    public synchronized boolean updateGameIfNeeded() {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastGameUpdateMillis < GameConfig.GAME_UPDATE_INTERVAL_MS) {
            return false;
        }

        updateGame();
        lastGameUpdateMillis = currentTime;

        return true;
    }

    public synchronized GameSnapshot movePlayer(int playerId, Direction direction) {
        if (matchStatus == MatchStatus.GAME_OVER) {
            return buildSnapshot(playerId);
        }

        PlayerShip player = getOrCreatePlayer(playerId);
        player.move(direction);

        eventBus.notify(new GameEvent(
                GameEventType.PLAYER_MOVED,
                "Jugador " + playerId + " movido hacia " + direction
        ));

        return buildSnapshot(playerId);
    }

    public synchronized GameSnapshot shoot(int playerId) {
        if (matchStatus == MatchStatus.GAME_OVER) {
            return buildSnapshot(playerId);
        }

        PlayerShip player = getOrCreatePlayer(playerId);

        Projectile projectile = entityFactory.createProjectile(
                generateEntityId(),
                ProjectileOwner.PLAYER,
                player.getX(),
                GameConfig.PLAYER_Y - 2,
                GameConfig.PLAYER_PROJECTILE_SPEED
        );

        projectiles.add(projectile);

        eventBus.notify(new GameEvent(
                GameEventType.PLAYER_SHOT,
                "Jugador " + playerId + " disparo un proyectil"
        ));

        return buildSnapshot(playerId);
    }

    public synchronized void updateGame() {
        if (matchStatus == MatchStatus.GAME_OVER) {
            return;
        }

        alienShootingSystem.tryAlienShoot(
                aliens,
                projectiles,
                entityFactory,
                generateEntityId()
        );

        projectileSystem.updateProjectiles(projectiles);
        alienMovementSystem.updateAliens(aliens);
        alienMovementSystem.updateUfos(ufos);

        collisionSystem.processCollisions(
                players,
                aliens,
                projectiles,
                bunkers,
                ufos
        );

        verifyAllPlayerLives();
        verifyAlienArrival();
        verifyWaveCleared();
    }

    public synchronized GameSnapshot creaAndBuildSnapshot(
            int playerId,
            AlienType type,
            int x,
            int y
    ) {
        createAlien(type, x, y);
        return buildSnapshot(playerId);
    }

    public synchronized GameSnapshot spawnAlienAndBuildSnapshot(
        int playerId,
        int x,
        int y,
        int points
    ) {
        createAlien(AlienType.SQUID, x, y, points);
        return buildSnapshot(playerId);
    }

    public synchronized GameSnapshot spawnUfoAndBuildSnapshot(
            int playerId,
            int x,
            int points,
            Direction direction
    ) {
        createUfo(x, points, direction);
        return buildSnapshot(playerId);
    }

    public synchronized GameSnapshot setAlienSpeedAndBuildSnapshot(
            int playerId,
            int speed
    ) {
        alienMovementSystem.setAlienSpeed(speed);

        eventBus.notify(new GameEvent(
                GameEventType.GAME_UPDATED,
                "Velocidad de aliens actualizada a " + speed
        ));

        return buildSnapshot(playerId);
    }

    public synchronized GameSnapshot updateBunkersAndBuildSnapshot(
            int playerId,
            int healthPercentage
    ) {
        updateAllBunkers(healthPercentage);
        return buildSnapshot(playerId);
    }

    public synchronized void createAlien(AlienType type, int x, int y) {
        AlienUnit alien = entityFactory.createAlien(
                generateEntityId(),
                type,
                x,
                y
        );

        aliens.add(alien);

        eventBus.notify(new GameEvent(
                GameEventType.ALIEN_CREATED,
                "Alien " + type + " creado en (" + x + "," + y + ")"
        ));
    }

    public synchronized void createAlien(AlienType type, int x, int y, int points) {
        AlienUnit alien = entityFactory.createAlien(
                generateEntityId(),
                type,
                x,
                y,
                points
        );

        aliens.add(alien);

        eventBus.notify(new GameEvent(
                GameEventType.ALIEN_CREATED,
                "Alien creado en (" + x + "," + y + ") con " + points + " puntos"
        ));
    }

    public synchronized void createUfo(int x, int points, Direction direction) {
        UfoBonus ufo = entityFactory.createUfo(
                generateEntityId(),
                x,
                GameConfig.UFO_Y,
                points,
                direction,
                GameConfig.INITIAL_UFO_SPEED
        );

        ufos.add(ufo);

        eventBus.notify(new GameEvent(
                GameEventType.UFO_CREATED,
                "OVNI creado con " + points + " puntos"
        ));
    }

    public synchronized void updateAllBunkers(int healthPercentage) {
        bunkers.forEach(bunker -> bunker.setHealthPercentage(healthPercentage));

        eventBus.notify(new GameEvent(
                GameEventType.BUNKERS_UPDATED,
                "Bunkers actualizados a " + healthPercentage + "%"
        ));
    }

    public synchronized GameSnapshot buildSnapshot(int playerId) {
        PlayerShip player = getOrCreatePlayer(playerId);

        return new GameSnapshot(
                player.toState(),
                matchStatus,
                players.size(),
                aliens.size(),
                projectiles.size(),
                bunkers.size(),
                ufos.size(),
                buildPlayerStates(),
                buildAlienStates(),
                buildProjectileStates(),
                buildBunkerStates(),
                buildUfoStates()
        );
    }

    public synchronized GameSnapshot buildSpectatorSnapshot() {
        PlayerState viewerState;

        PlayerShip firstPlayer = getFirstPlayer();

        if (firstPlayer != null) {
            viewerState = firstPlayer.toState();
        } else {
            viewerState = new PlayerState(0, 50, GameConfig.PLAYER_Y, 0, 0);
        }

        return new GameSnapshot(
                viewerState,
                matchStatus,
                players.size(),
                aliens.size(),
                projectiles.size(),
                bunkers.size(),
                ufos.size(),
                buildPlayerStates(),
                buildAlienStates(),
                buildProjectileStates(),
                buildBunkerStates(),
                buildUfoStates()
        );
    }

    public synchronized int getPlayerCount() {
        return players.size();
    }

    public synchronized int getAlienCount() {
        return aliens.size();
    }

    public synchronized int getProjectileCount() {
        return projectiles.size();
    }

    public synchronized int getBunkerCount() {
        return bunkers.size();
    }

    public synchronized int getUfoCount() {
        return ufos.size();
    }

    private GameList<PlayerState> buildPlayerStates() {
        GameList<PlayerState> states = new GameList<>();

        players.forEach(player -> states.add(player.toState()));

        return states;
    }

    private GameList<AlienState> buildAlienStates() {
        GameList<AlienState> states = new GameList<>();

        aliens.forEach(alien -> {
            if (alien.isActive()) {
                states.add(alien.toState());
            }
        });

        return states;
    }

    private GameList<ProjectileState> buildProjectileStates() {
        GameList<ProjectileState> states = new GameList<>();

        projectiles.forEach(projectile -> {
            if (projectile.isActive()) {
                states.add(projectile.toState());
            }
        });

        return states;
    }

    private GameList<BunkerState> buildBunkerStates() {
        GameList<BunkerState> states = new GameList<>();

        bunkers.forEach(bunker -> {
            if (bunker.isActive()) {
                states.add(bunker.toState());
            }
        });

        return states;
    }

    private GameList<UfoState> buildUfoStates() {
        GameList<UfoState> states = new GameList<>();

        ufos.forEach(ufo -> {
            if (ufo.isActive()) {
                states.add(ufo.toState());
            }
        });

        return states;
    }

    private void createInitialBunkers() {
        bunkers.add(entityFactory.createBunker(generateEntityId(), 15, GameConfig.BUNKER_Y));
        bunkers.add(entityFactory.createBunker(generateEntityId(), 35, GameConfig.BUNKER_Y));
        bunkers.add(entityFactory.createBunker(generateEntityId(), 60, GameConfig.BUNKER_Y));
        bunkers.add(entityFactory.createBunker(generateEntityId(), 80, GameConfig.BUNKER_Y));
    }

    private void createInitialAlienWave() {
        int startX = 10;
        int startY = 15;
        int separationX = 8;
        int separationY = 6;

        for (int row = 0; row < 3; row++) {
            AlienType type = getAlienTypeByRow(row);

            for (int column = 0; column < 5; column++) {
                int x = startX + (column * separationX);
                int y = startY + (row * separationY);

                createAlien(type, x, y);
            }
        }
    }

    private AlienType getAlienTypeByRow(int row) {
        if (row == 0) {
            return AlienType.SQUID;
        }

        if (row == 1) {
            return AlienType.CRAB;
        }

        return AlienType.OCTOPUS;
    }

    private void verifyAllPlayerLives() {
        final boolean[] allPlayersDead = {true};

        players.forEach(player -> {
            if (player.getLives() > 0) {
                allPlayersDead[0] = false;
            }
        });

        if (!players.isEmpty() && allPlayersDead[0]) {
            matchStatus = MatchStatus.GAME_OVER;

            eventBus.notify(new GameEvent(
                    GameEventType.GAME_OVER,
                    "Todos los jugadores se quedaron sin vidas"
            ));
        }
    }

    private void verifyAlienArrival() {
        final boolean[] alienReachedBase = {false};

        aliens.forEach(alien -> {
            if (alien.isActive()
                    && alien.getY() + alien.getHeight() >= GameConfig.ALIEN_INVASION_LIMIT_Y) {
                alienReachedBase[0] = true;
            }
        });

        if (!alienReachedBase[0]) {
            return;
        }

        players.forEach(PlayerShip::loseLife);

        aliens.clear();
        projectiles.clear();
        createInitialAlienWave();

        verifyAllPlayerLives();

        eventBus.notify(new GameEvent(
                GameEventType.GAME_UPDATED,
                "Los aliens llegaron a la base. Todos los jugadores pierden una vida"
        ));
    }

    private void verifyWaveCleared() {
        if (!aliens.isEmpty() || matchStatus == MatchStatus.GAME_OVER) {
            return;
        }

        players.forEach(player -> {
            player.addLife();
            scoreSystem.addBonus(player, GameConfig.SCORE_PER_WAVE);
        });

        alienMovementSystem.increaseAlienSpeed();
        createInitialAlienWave();

        eventBus.notify(new GameEvent(
                GameEventType.ALIENS_CLEARED,
                "Oleada completada. Se crea una nueva oleada con mayor velocidad"
        ));
    }

    private PlayerShip findPlayerById(int playerId) {
        return players.find(player -> player.getPlayerId() == playerId);
    }

    private PlayerShip getOrCreatePlayer(int playerId) {
        PlayerShip player = findPlayerById(playerId);

        if (player == null) {
            player = new PlayerShip(playerId);
            players.add(player);

            eventBus.notify(new GameEvent(
                    GameEventType.PLAYER_REGISTERED,
                    "Jugador creado automaticamente con id " + playerId
            ));
        }

        return player;
    }

    private PlayerShip getFirstPlayer() {
        if (players.isEmpty()) {
            return null;
        }

        return players.get(0);
    }

    private int generateEntityId() {
        int generatedId = nextEntityId;
        nextEntityId++;
        return generatedId;
    }
}