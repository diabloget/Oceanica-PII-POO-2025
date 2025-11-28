package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandCreateCharacter extends Command {

    public CommandCreateCharacter(String[] args) {
        super(CommandType.CREATE_CHARACTER, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        // El servidor procesa esto en Game.java para agregar el Fighter al Player
        threadServidor.server.executeCommand(this, threadServidor);
    }

    @Override
    public void processInClient(Client client) {
        client.getApp().writeLog("Personaje creado: " + getParameters()[1]);
    }
}