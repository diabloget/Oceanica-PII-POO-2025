package diblo.oceanica.servidor;

import diblo.oceanica.models.commands.Command;
import diblo.oceanica.models.Game;
import diblo.oceanica.models.Player;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.function.Consumer;

public class Server {
    private final int PORT = 35500;
    private final int MAX_CONNECTIONS = 4; // [cite: 11] Hasta 4 civilizaciones
    private ServerSocket serverSocket;
    private ArrayList<ThreadServidor> connectedClients;
    private ThreadConnections connectionsThread;

    // Lógica del juego
    private Game game;

    // Para logs (Desacoplado de la UI)
    private Consumer<String> logger;

    public Server(Consumer<String> logger) {
        this.logger = logger;
        this.connectedClients = new ArrayList<>();
        this.game = new Game(this); // El juego conoce al servidor para enviar respuestas
        this.init();
    }

    private void init() {
        try {
            serverSocket = new ServerSocket(PORT);
            log("Server iniciado en puerto " + PORT);

            connectionsThread = new ThreadConnections(this);
            connectionsThread.start();
        } catch (IOException ex) {
            log("Error iniciando server: " + ex.getMessage());
        }
    }

    // Método central para ejecutar comandos que vienen de los clientes
    public void executeCommand(Command comando, ThreadServidor sourceThread) {
        // Delegamos la lógica al objeto Game
        game.processCommand(comando, sourceThread);
    }

    // Método seguro para escribir en la UI del servidor
    public void log(String msg) {
        if (logger != null) logger.accept(msg);
        else System.out.println(msg);
    }

    public void broadcast(Command comando) {
        for (ThreadServidor client : connectedClients) {
            client.sendCommand(comando);
        }
    }

    public void sendToPrivate(String playerName, Command comando) {
        for (ThreadServidor client : connectedClients) {
            if (client.getPlayerName().equalsIgnoreCase(playerName)) {
                client.sendCommand(comando);
                return;
            }
        }
    }

    public ArrayList<ThreadServidor> getConnectedClients() { return connectedClients; }
    public int getMaxConnections() { return MAX_CONNECTIONS; }
    public ServerSocket getServerSocket() { return serverSocket; }
    public Game getGame() { return game; }
}