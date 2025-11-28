package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandMessage extends Command {

    public CommandMessage(String[] args) {
        super(CommandType.MESSAGE, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        // El servidor recibe el mensaje y decide reenviarlo a todos (Broadcast)
        this.setIsBroadcast(true);
    }

    @Override
    public void processInClient(Client client) {
        // Message "string"
        // CORRECCIÓN: Usar getApp().writeLog() en lugar de getRefFrame()
        if (this.getParameters().length > 1) {
            client.getApp().writeLog("Mensaje recibido: " + this.getParameters()[1]);
        }
    }
}
