package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandGiveup extends Command {

    public CommandGiveup(String[] args) {
        super(CommandType.GIVEUP, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        this.setIsBroadcast(true);
        threadServidor.isActive = false;
        System.out.println(threadServidor.getPlayerName() + " se ha rendido.");
    }

    @Override
    public void processInClient(Client client) {
        client.getApp().writeLog("Te has rendido.");
    }
}