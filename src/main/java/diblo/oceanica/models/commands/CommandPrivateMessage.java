package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandPrivateMessage extends Command {

    public CommandPrivateMessage(String[] args) {
        super(CommandType.PRIVATE_MESSAGE, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        this.setIsBroadcast(false);
    }

    @Override
    public void processInClient(Client client) {
        //private_message Andres "Hola mundo"
        client.getApp().writeLog("Mensaje para " + this.getParameters()[1] + ": " + this.getParameters()[2]);
    }
}