package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandAttack extends Command {

    public CommandAttack(String[] args) { //ATTACK Andres 5 7
        super(CommandType.ATTACK, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        this.setIsBroadcast(false);
    }

    @Override
    public void processInClient(Client client) {
        System.out.println("Procesando un attack");
    }
}
