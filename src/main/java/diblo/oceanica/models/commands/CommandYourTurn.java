package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandYourTurn extends Command {

    public CommandYourTurn(String[] args) {
        super(CommandType.YOUR_TURN, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        // El servidor lo genera, no lo recibe
    }

    @Override
    public void processInClient(Client client) {
        client.getApp().writeLog("¡Es tu turno!");
    }
}
