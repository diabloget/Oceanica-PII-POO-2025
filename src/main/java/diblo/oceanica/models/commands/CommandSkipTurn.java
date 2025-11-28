package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandSkipTurn extends Command {

    public CommandSkipTurn(String[] args) {
        super(CommandType.SKIP_TURN, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        threadServidor.server.executeCommand(this, threadServidor);
    }

    @Override
    public void processInClient(Client client) {
        client.getApp().writeLog("Has saltado tu turno.");
    }
}