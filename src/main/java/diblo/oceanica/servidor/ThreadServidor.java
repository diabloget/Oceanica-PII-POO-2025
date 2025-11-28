package diblo.oceanica.servidor;

import diblo.oceanica.models.commands.Command;
import diblo.oceanica.models.Player;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ThreadServidor extends Thread {
    public Server server; // público para acceso fácil si se requiere
    private Socket socket;
    private ObjectInputStream objectListener;
    private ObjectOutputStream objectSender;

    // Referencia lógica al jugador
    private Player player;

    private boolean isRunning = true;
    public boolean isActive = true;

    // Nombre temporal hasta que se cree el Player
    private String tempName = "Unknown";

    public ThreadServidor(Server server, Socket socket) {
        this.server = server;
        this.socket = socket;
        try {
            objectSender = new ObjectOutputStream(socket.getOutputStream());
            objectSender.flush();
            objectListener = new ObjectInputStream(socket.getInputStream());
        } catch (IOException ex) {
            server.log("Error creando streams: " + ex.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            while (isRunning) {
                Command comando = (Command) objectListener.readObject();
                server.log("Recibido de " + tempName + ": " + comando.toString());

                // CORRECCIÓN: Pasamos 'this' (el hilo actual) como segundo parámetro
                server.executeCommand(comando, this);
            }
        } catch (IOException | ClassNotFoundException ex) {
            server.log("Cliente desconectado: " + tempName);
            closeConnection();
        }
    }

    // --- NUEVO MÉTODO: Necesario para que el Server envíe mensajes ---
    public void sendCommand(Command command) {
        try {
            objectSender.writeObject(command);
            objectSender.flush();
        } catch (IOException ex) {
            server.log("Error enviando comando a " + tempName);
        }
    }

    private void closeConnection() {
        isActive = false;
        isRunning = false;
        try {
            socket.close();
        } catch (IOException ex) { }
    }

    // --- GETTERS Y SETTERS PARA PLAYER ---
    public void setPlayer(Player player) {
        this.player = player;
        this.tempName = player.getName();
    }

    public Player getPlayer() {
        return player;
    }

    public String getPlayerName() {
        return tempName;
    }
}
