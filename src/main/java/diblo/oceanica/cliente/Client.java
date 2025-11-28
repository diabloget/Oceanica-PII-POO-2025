package diblo.oceanica.cliente;

import diblo.oceanica.ui.OceanicaClientApp; // Importar la UI
import diblo.oceanica.models.commands.CommandFactory;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Client {
    private final int PORT = 35500;
    private final String IP_ADDRESS = "localhost";
    private Socket socket;

    // Referencia a la UI de JavaFX
    private OceanicaClientApp app;

    public ObjectInputStream objectListener;
    public ObjectOutputStream objectSender;
    private ThreadClient threadClient;

    public String name;

    public Client(OceanicaClientApp app, String name) {
        this.app = app;
        this.name = name;
        this.connect();
    }

    private void connect (){
        try {
            socket = new Socket(IP_ADDRESS , PORT);
            objectSender =  new ObjectOutputStream (socket.getOutputStream());
            objectSender.flush();
            objectListener =  new ObjectInputStream (socket.getInputStream());

            threadClient =  new ThreadClient(this);
            threadClient.start();

            // Envía el nombre al conectarse
            String args[] = {"NAME", this.name};
            objectSender.writeObject(CommandFactory.getCommand(args));

            app.writeLog("Conectado al servidor como " + name);

        } catch (IOException ex) {
            app.writeLog("Error conectando: " + ex.getMessage());
        }
    }

    public OceanicaClientApp getApp() {
        return app;
    }

    // Getters de streams...
    public ObjectInputStream getObjectListener() { return objectListener; }
    public ObjectOutputStream getObjectSender() { return objectSender; }
}