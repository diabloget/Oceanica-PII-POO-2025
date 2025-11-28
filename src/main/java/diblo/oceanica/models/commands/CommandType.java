package diblo.oceanica.models.commands;
public enum CommandType {
    // Comandos originales
    ATTACK (4),          // ATTACK [Enemigo] [LuchadorPropio] [Ataque] [Coords/Params]
    MESSAGE (2),         // MESSAGE "Texto"
    PRIVATE_MESSAGE(3),  // PRIVATE_MESSAGE [Usuario] "Texto"
    GIVEUP (1),          // GIVEUP
    NAME (2),            // NAME [NombreUsuario]
    SETUP_PLAYER(1),

    CREATE_CHARACTER(8),

    START_GAME(1),

    SKIP_TURN(1),

    CONSULT_CELL(3),

    GET_LOG(1),

    QUERY_ENEMY(2),

    SHOW_MAP_OCCUPIED(1),

    SHOW_MAP_HEALTH(1),

    UPDATE_CELL(5),
    
    YOUR_TURN(1);

    private int requiredParameters;

    private CommandType(int requiredParameters) {
        this.requiredParameters = requiredParameters;
    }

    public int getRequiredParameters() {
        return requiredParameters;
    }
}