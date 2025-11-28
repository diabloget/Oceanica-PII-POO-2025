package diblo.oceanica.servidor;

import java.io.IOException;
import java.net.Socket;

public class ThreadConnections extends Thread {
    private Server server;

    public ThreadConnections(Server server) {
        this.server = server;
    }

    @Override
    public void run() {
        while (server.getConnectedClients().size() < server.getMaxConnections()) {
            server.log("Esperando conexiones...");
            try {
                Socket newSocket = server.getServerSocket().accept();

                ThreadServidor newServerThread = new ThreadServidor(server, newSocket);
                server.getConnectedClients().add(newServerThread);
                newServerThread.start();

                server.log("Nuevo cliente conectado desde: " + newSocket.getInetAddress());

            } catch (IOException ex) {
                server.log("Error en conexión: " + ex.getMessage());
            }
        }
    }
}
