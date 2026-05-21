package com.spaceinvaders.network;

import com.spaceinvaders.domain.state.Direction;
import com.spaceinvaders.domain.state.GameSnapshot;
import com.spaceinvaders.domain.entity.AlienType;
import com.spaceinvaders.engine.MatchController;
import com.spaceinvaders.protocol.CommandParser;
import com.spaceinvaders.protocol.Message;
import com.spaceinvaders.protocol.MessageCodec;
import com.spaceinvaders.protocol.MessageType;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 */
public class ClientSession implements Runnable {

    private final int clientId;
    private final Socket clientSocket;
    private final MessageCodec messageCodec;
    private final CommandParser commandParser;
    private final MatchController matchController;

    private BufferedReader input;
    private PrintWriter output;

    private boolean running;
    private String clientRole;

    /**
     * Constructor de la sesión de cliente.
     *
     * @param clientId Identificador único asignado al cliente.
     * @param clientSocket Socket de comunicación con el cliente.
     * @param matchController Controlador compartido de la partida.
     */
    public ClientSession(int clientId, Socket clientSocket, MatchController matchController) {
        this.clientId = clientId;
        this.clientSocket = clientSocket;
        this.matchController = matchController;
        this.messageCodec = new MessageCodec();
        this.commandParser = new CommandParser();
        this.running = true;
        this.clientRole = "UNDEFINED";
    }

    private void processTickMessage() {
        GameSnapshot snapshot;

        if (clientRole.equals("PLAYER")) {
            matchController.updateGameIfNeeded();

            snapshot = matchController.buildSnapshot(clientId);

            sendMessage(messageCodec.buildTickAcceptedMessage());
            sendMessage(messageCodec.buildSnapshotMessage(snapshot));

            return;
        }

        if (clientRole.equals("SPECTATOR")) {
            snapshot = matchController.buildSpectatorSnapshot();

            sendMessage(messageCodec.buildSnapshotMessage(snapshot));

            return;
        }

        sendMessage(messageCodec.buildErrorMessage("Cliente no registrado"));
    }

    @Override
    public void run() {
        try {
            initializeStreams();
            sendMessage(messageCodec.buildWelcomeMessage(clientId));

            System.out.println("[Servidor] Cliente " + clientId + " conectado desde "
                    + clientSocket.getInetAddress().getHostAddress());

            listenClientMessages();

        } catch (IOException exception) {
            System.out.println("[Servidor] Error con el cliente " + clientId + ": "
                    + exception.getMessage());
        } finally {
            closeSession();
        }
    }

    private void initializeStreams() throws IOException {
        input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        output = new PrintWriter(clientSocket.getOutputStream(), true);
    }

    private void listenClientMessages() throws IOException {
        String receivedMessage;

        while (running && (receivedMessage = input.readLine()) != null) {
            System.out.println("[Cliente " + clientId + "] " + receivedMessage);
            processMessage(receivedMessage);
        }
    }

    /**
     * @param rawMessage Mensaje recibido.
     */
    private void processMessage(String rawMessage) {
        Message message = commandParser.parse(rawMessage);

        if (message.getType() == MessageType.UNKNOWN) {
            sendMessage(messageCodec.buildErrorMessage("Comando no reconocido o formato invalido"));
            return;
        }

        switch (message.getType()) {
            case HELLO:
                processHelloMessage(message);
                break;

            case PING:
                sendMessage(messageCodec.buildPongMessage());
                break;

            case MOVE:
                processMoveMessage(message);
                break;

            case SHOT:
                processShotMessage(message);
                break;

            case TICK:
                processTickMessage();
                break;

            case SPAWN_ALIEN:
                processSpawnAlienMessage(message);
                break;

            case SPAWN_UFO:
                processSpawnUfoMessage(message);
                break;

            case SET_SPEED:
                processSetSpeedMessage(message);
                break;

            case SET_BUNKERS:
                processSetBunkersMessage(message);
                break;

            case DISCONNECT:
                processDisconnectMessage();
                break;

            default:
                sendMessage(messageCodec.buildErrorMessage("Mensaje no soportado"));
                break;
        }
    }
    private void processHelloMessage(Message message) {
        if (!message.hasParameter("role")) {
            sendMessage(messageCodec.buildErrorMessage("Falta parametro role"));
            return;
        }

        String role = message.getParameter("role").toUpperCase();

        if (!role.equals("PLAYER") && !role.equals("SPECTATOR")) {
            sendMessage(messageCodec.buildErrorMessage("Rol no soportado"));
            return;
        }

        this.clientRole = role;

        if (clientRole.equals("PLAYER")) {
            matchController.registerPlayer(clientId);
        }

        sendMessage(messageCodec.buildRegisteredMessage(clientId, clientRole));

        GameSnapshot snapshot;

        if (clientRole.equals("PLAYER")) {
            snapshot = matchController.buildSnapshot(clientId);
        } else {
            snapshot = matchController.buildSpectatorSnapshot();
        }

        sendMessage(messageCodec.buildSnapshotMessage(snapshot));
    }

    private void processMoveMessage(Message message) {
        if (!clientRole.equals("PLAYER")) {
            sendMessage(messageCodec.buildErrorMessage("Solo los jugadores pueden moverse"));
            return;
        }

        if (!message.hasParameter("dir")) {
            sendMessage(messageCodec.buildErrorMessage("Falta parametro dir"));
            return;
        }

        String directionText = message.getParameter("dir").toUpperCase();

        Direction direction;

        if (directionText.equals("LEFT")) {
            direction = Direction.LEFT;
        } else if (directionText.equals("RIGHT")) {
            direction = Direction.RIGHT;
        } else {
            sendMessage(messageCodec.buildErrorMessage("Direccion no soportada"));
            return;
        }

        GameSnapshot snapshot = matchController.movePlayer(clientId, direction);

        sendMessage(messageCodec.buildSnapshotMessage(snapshot));
    }
    private void processSpawnAlienMessage(Message message) {
        if (!clientRole.equals("PLAYER")) {
            sendMessage(messageCodec.buildErrorMessage("Solo jugadores pueden ejecutar comandos administrativos"));
            return;
        }

        if (!message.hasParameter("x") || !message.hasParameter("y") || !message.hasParameter("type")) {
            sendMessage(messageCodec.buildErrorMessage("Faltan parametros para SPAWN_ALIEN"));
            return;
        }

        try {
            int x = Integer.parseInt(message.getParameter("x"));
            int y = Integer.parseInt(message.getParameter("y"));
            AlienType type = AlienType.valueOf(message.getParameter("type").toUpperCase());

            GameSnapshot snapshot = matchController.spawnAlienAndBuildSnapshot(
                    clientId,
                    type,
                    x,
                    y
            );

            sendMessage(messageCodec.buildAdminAcceptedMessage("SPAWN_ALIEN"));
            sendMessage(messageCodec.buildSnapshotMessage(snapshot));

        } catch (IllegalArgumentException exception) {
            sendMessage(messageCodec.buildErrorMessage("Parametros invalidos para SPAWN_ALIEN"));
        }
    }

    private void processSpawnUfoMessage(Message message) {
        if (!clientRole.equals("PLAYER")) {
            sendMessage(messageCodec.buildErrorMessage("Solo jugadores pueden ejecutar comandos administrativos"));
            return;
        }

        if (!message.hasParameter("x") || !message.hasParameter("points") || !message.hasParameter("dir")) {
            sendMessage(messageCodec.buildErrorMessage("Faltan parametros para SPAWN_UFO"));
            return;
        }

        try {
            int x = Integer.parseInt(message.getParameter("x"));
            int points = Integer.parseInt(message.getParameter("points"));

            String directionText = message.getParameter("dir").toUpperCase();
            Direction direction;

            if (directionText.equals("LEFT")) {
                direction = Direction.LEFT;
            } else if (directionText.equals("RIGHT")) {
                direction = Direction.RIGHT;
            } else {
                sendMessage(messageCodec.buildErrorMessage("Direccion de OVNI no soportada"));
                return;
            }

            GameSnapshot snapshot = matchController.spawnUfoAndBuildSnapshot(
                    clientId,
                    x,
                    points,
                    direction
            );

            sendMessage(messageCodec.buildAdminAcceptedMessage("SPAWN_UFO"));
            sendMessage(messageCodec.buildSnapshotMessage(snapshot));

        } catch (NumberFormatException exception) {
            sendMessage(messageCodec.buildErrorMessage("Parametros numericos invalidos para SPAWN_UFO"));
        }
    }

    private void processSetSpeedMessage(Message message) {
        if (!clientRole.equals("PLAYER")) {
            sendMessage(messageCodec.buildErrorMessage("Solo jugadores pueden ejecutar comandos administrativos"));
            return;
        }

        if (!message.hasParameter("value")) {
            sendMessage(messageCodec.buildErrorMessage("Falta parametro value"));
            return;
        }

        try {
            int speed = Integer.parseInt(message.getParameter("value"));

            if (speed <= 0) {
                sendMessage(messageCodec.buildErrorMessage("La velocidad debe ser mayor a 0"));
                return;
            }

            GameSnapshot snapshot = matchController.setAlienSpeedAndBuildSnapshot(
                    clientId,
                    speed
            );

            sendMessage(messageCodec.buildAdminAcceptedMessage("SET_SPEED"));
            sendMessage(messageCodec.buildSnapshotMessage(snapshot));

        } catch (NumberFormatException exception) {
            sendMessage(messageCodec.buildErrorMessage("Velocidad invalida"));
        }
    }

    private void processSetBunkersMessage(Message message) {
        if (!clientRole.equals("PLAYER")) {
            sendMessage(messageCodec.buildErrorMessage("Solo jugadores pueden ejecutar comandos administrativos"));
            return;
        }

        if (!message.hasParameter("value")) {
            sendMessage(messageCodec.buildErrorMessage("Falta parametro value"));
            return;
        }

        try {
            int health = Integer.parseInt(message.getParameter("value"));

            if (health < 0 || health > 100) {
                sendMessage(messageCodec.buildErrorMessage("El estado de bunkers debe estar entre 0 y 100"));
                return;
            }

            GameSnapshot snapshot = matchController.updateBunkersAndBuildSnapshot(
                    clientId,
                    health
            );

            sendMessage(messageCodec.buildAdminAcceptedMessage("SET_BUNKERS"));
            sendMessage(messageCodec.buildSnapshotMessage(snapshot));

        } catch (NumberFormatException exception) {
            sendMessage(messageCodec.buildErrorMessage("Valor invalido para bunkers"));
        }
    }
    private void processShotMessage(Message message) {
        if (!clientRole.equals("PLAYER")) {
            sendMessage(messageCodec.buildErrorMessage("Solo los jugadores pueden disparar"));
            return;
        }

        GameSnapshot snapshot = matchController.shoot(clientId);

        sendMessage(messageCodec.buildShotAcceptedMessage());
        sendMessage(messageCodec.buildSnapshotMessage(snapshot));
    }

    private void processDisconnectMessage() {
        sendMessage(messageCodec.buildByeMessage(clientId));
        running = false;
    }

    /**
     * @param message Mensaje que será enviado.
     */
    public void sendMessage(String message) {
        if (output != null) {
            output.println(message);
        }
    }

    private void closeSession() {
        running = false;

        try {
            if (input != null) {
                input.close();
            }

            if (output != null) {
                output.close();
            }

            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }

            System.out.println("[Servidor] Cliente " + clientId + " desconectado.");

        } catch (IOException exception) {
            System.out.println("[Servidor] Error al cerrar cliente " + clientId + ": "
                    + exception.getMessage());
        }
    }
}