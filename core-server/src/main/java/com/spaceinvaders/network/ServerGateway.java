package com.spaceinvaders.network;

import com.spaceinvaders.config.ServerConfig;
import com.spaceinvaders.engine.MatchController;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/* La clase ServerGateway representa la puerta de enlace del servidor */
public class ServerGateway {

    private ServerSocket serverSocket;
    private boolean running;
    private int clientCounter;

    private final MatchController matchController;

    public ServerGateway() {
        this.running = false;
        this.clientCounter = 0;
        this.matchController = new MatchController();
    }

    public void startServer() {
        try {
            serverSocket = new ServerSocket(ServerConfig.SERVER_PORT);
            running = true;

            System.out.println("======================================");
            System.out.println(" " + ServerConfig.SERVER_NAME);
            System.out.println(" Puerto: " + ServerConfig.SERVER_PORT);
            System.out.println(" Estado: esperando clientes...");
            System.out.println("======================================");

            acceptClients();

        } catch (IOException exception) {
            System.out.println("[Servidor] No se pudo iniciar el servidor: "
                    + exception.getMessage());
        } finally {
            stopServer();
        }
    }

    private void acceptClients() throws IOException {
        while (running) {
            Socket clientSocket = serverSocket.accept();

            clientCounter++;

            ClientSession clientSession = new ClientSession(
                    clientCounter,
                    clientSocket,
                    matchController
            );

            Thread clientThread = new Thread(clientSession);

            clientThread.start();
        }
    }

    public void stopServer() {
        running = false;

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            System.out.println("[Servidor] Servidor detenido.");

        } catch (IOException exception) {
            System.out.println("[Servidor] Error al detener el servidor: "
                    + exception.getMessage());
        }
    }
}