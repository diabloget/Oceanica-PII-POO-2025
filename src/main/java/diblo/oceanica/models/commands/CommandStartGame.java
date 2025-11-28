package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandStartGame extends Command {

    public CommandStartGame(String[] args) {
        super(CommandType.START_GAME, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        // Marca al jugador como LISTO en la lógica del juego
        threadServidor.server.executeCommand(this, threadServidor);
    }

    @Override
    public void processInClient(Client client) {
        // El servidor nos avisa que el juego arrancó
        client.getApp().writeLog(">>> ¡LA PARTIDA HA COMENZADO! <<<");
        // Aquí podrías habilitar botones de ataque si los tenías deshabilitados
    }
}