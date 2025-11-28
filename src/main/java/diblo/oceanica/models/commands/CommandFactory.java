package diblo.oceanica.models.commands;

public class CommandFactory {

    public static Command getCommand(String[] args){
        if (args == null || args.length == 0) return null;
        String type = args[0].toUpperCase();

        switch (type) {
            case "ATTACK":
                return new CommandAttack(args);
            case "MESSAGE":
                return new CommandMessage(args);
            case "PRIVATE_MESSAGE":
                return new CommandPrivateMessage(args);
            case "GIVEUP":
                return new CommandGiveup(args);
            case "NAME":
                return new CommandName(args);

            // --- AGREGAR ESTOS OBLIGATORIAMENTE ---
            case "START_GAME":
                return new CommandStartGame(args); // Asegúrate de tener esta clase
            case "SKIP":
            case "SKIP_TURN":
                return new CommandSkipTurn(args); // Asegúrate de tener esta clase
            case "SETUP_PLAYER":
                return new CommandSetupPlayer(args);
            case "UPDATE_CELL":
                return new CommandUpdateCell(args);

            default:
                return null;
        }
    }
}