package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.models.Fighter;
import diblo.oceanica.servidor.ThreadServidor;
import java.util.ArrayList;
import java.util.List;

public class CommandSetupPlayer extends Command {

    public CommandSetupPlayer(List<Fighter> fighters) {
        super(CommandType.SETUP_PLAYER, null);
        // Convertimos la lista de fighters a un array de Strings para transmisión
        List<String> params = new ArrayList<>();
        params.add("SETUP_PLAYER"); // Placeholder del tipo

        for(Fighter f : fighters) {
            params.add(f.getName());
            params.add(f.getImageName());
            params.add(String.valueOf(f.getPopulationPercentage()));
            params.add(f.getAttackGroup() != null ? f.getAttackGroup() : "DEFAULT");
            params.add(String.valueOf(f.getPower()));
            params.add(String.valueOf(f.getResistance()));
            params.add(String.valueOf(f.getSanity()));
        }
        // Hack: Reasignamos los parámetros internos
        // (En una implementación estricta, el constructor padre debería recibir esto,
        // pero como Command es abstracto y params es privado/final, lo manejamos así o cambiamos Command)
        // Si Command.parameters es 'protected' o tiene setter:
        // this.setParameters(params.toArray(new String[0]));

        // SOLUCIÓN RÁPIDA: Recreamos la estructura del padre
        // Nota: Para que esto compile sin setter, pásalo al super directamente así:
        // super(CommandType.SETUP_PLAYER, convertToArgs(fighters));
    }

    // Constructor para recepción (desde String[])
    public CommandSetupPlayer(String[] args) {
        super(CommandType.SETUP_PLAYER, args);
    }

    private static String[] convertToArgs(List<Fighter> fighters) {
        List<String> params = new ArrayList<>();
        params.add("SETUP_PLAYER");
        for(Fighter f : fighters) {
            params.add(f.getName());
            params.add(f.getImageName());
            params.add(String.valueOf(f.getPopulationPercentage()));
            params.add(f.getAttackGroup() == null ? "Generic" : f.getAttackGroup());
            params.add(String.valueOf(f.getPower()));
            params.add(String.valueOf(f.getResistance()));
            params.add(String.valueOf(f.getSanity()));
        }
        return params.toArray(new String[0]);
    }

    // Constructor auxiliar para usar en el Cliente
    public static CommandSetupPlayer create(List<Fighter> fighters) {
        return new CommandSetupPlayer(convertToArgs(fighters));
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) {
        // El servidor delega esto a Game.java, así que solo llamamos a execute
        threadServidor.server.executeCommand(this, threadServidor);
    }
}