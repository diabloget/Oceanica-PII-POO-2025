package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandName extends Command {

    public CommandName(String[] args) {
        super(CommandType.NAME, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        // Marcamos que este mensaje debe retransmitirse a los demás para que sepan que alguien se conectó
        this.setIsBroadcast(true);


    }

    @Override
    public void processInClient(Client client) {
        // Actualizamos la interfaz gráfica del cliente
        if (this.getParameters().length > 1) {
            client.getApp().writeLog("Conectado el cliente: " + this.getParameters()[1]);
        }
    }
}
