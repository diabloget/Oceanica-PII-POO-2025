package diblo.oceanica.models;

import diblo.oceanica.models.attacks.*;
import diblo.oceanica.models.commands.*;
import diblo.oceanica.servidor.Server;
import diblo.oceanica.servidor.ThreadServidor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Game {
    private final Server server;
    private final List<Player> players;
    private int currentTurnIndex = 0;
    private boolean isGameRunning = false;

    public Game(Server server) {
        this.server = server;
        this.players = new ArrayList<>();
    }

    public void processCommand(Command cmd, ThreadServidor thread) {
        Player player = thread.getPlayer();

        switch (cmd.getType()) {
            case NAME:
                if (cmd.getParameters().length > 1) {
                    String playerName = cmd.getParameters()[1];
                    Player newPlayer = new Player(playerName, thread);
                    players.add(newPlayer);
                    thread.setPlayer(newPlayer);
                    server.log("Juego: Jugador registrado -> " + playerName);
                    server.broadcast(new CommandMessage(new String[]{"MESSAGE", "Server: " + playerName + " conectado. Esperando config..."}));
                }
                break;

            case SETUP_PLAYER:
                if (player != null) handleSetupPlayer(cmd, player);
                break;

            case START_GAME: // Por si lo usas manualmente
                // Lógica opcional si usas un botón de start global
                break;

            case ATTACK:
                if (isGameRunning && player != null) {
                    if (isPlayerTurn(player)) handleAttack(cmd, player);
                    else sendSystemMessage(player, "¡Espera tu turno!");
                } else {
                    sendSystemMessage(player, "El juego aún no inicia.");
                }
                break;

            case GIVEUP:
                if(player != null) nextTurn(); // Simplificado para avanzar
                break;

            case MESSAGE:
                String msgContent = cmd.getParameters()[1];
                String senderName = (player != null) ? player.getName() : "Desconocido";
                server.broadcast(new CommandMessage(new String[]{"MESSAGE", senderName + ": " + msgContent}));
                break;

            default:
                server.log("Comando no procesado: " + cmd.getType());
                break;
        }
    }

    // --- LÓGICA DE INICIO ---

    private void handleSetupPlayer(Command cmd, Player player) {
        String[] p = cmd.getParameters();
        player.getFighters().clear();

        try {
            // SETUP_PLAYER Name Img % Group Pow Res San ...
            int idx = 1;
            for(int i=0; i<3; i++) {
                String name = p[idx++];
                String img = p[idx++];
                double pct = Double.parseDouble(p[idx++]);
                String grp = p[idx++];
                int pow = Integer.parseInt(p[idx++]);
                int res = Integer.parseInt(p[idx++]);
                int san = Integer.parseInt(p[idx++]);

                player.addFighter(new Fighter(name, img, pct, grp, pow, res, san));
            }

            player.getMap().distributePopulation(player.getFighters());

            // Asignar dueño a las celdas
            for(int r=0; r<CivilizationMap.ROWS; r++) {
                for(int c=0; c<CivilizationMap.COLS; c++) {
                    player.getMap().getCell(r, c).setOwnerName(player.getName());
                }
            }

            player.setReady(true);
            server.log("Jugador " + player.getName() + " listo.");

            // 1. Enviar MI mapa a TODOS
            sendInitialMapDataToAll(player);

            // 2. Enviar mapas de OTROS a MÍ (Sincronización retroactiva)
            for (Player other : players) {
                if (!other.equals(player) && other.isReady()) {
                    sendMapOfPlayerToTarget(other, player);
                }
            }

            checkAllReady();

        } catch (Exception e) {
            server.log("Error setup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void checkAllReady() {
        if (players.size() < 2) return;
        boolean all = true;
        for(Player p : players) if(!p.isReady()) all = false;

        if(all && !isGameRunning) startGame();
    }

    private void startGame() {
        Collections.shuffle(players);
        isGameRunning = true;
        server.broadcast(new CommandMessage(new String[]{"MESSAGE", "--- BATALLA INICIADA ---"}));
        notifyTurn();
    }

    // --- LÓGICA DE ATAQUE ---

    private void handleAttack(Command cmd, Player attacker) {
        String[] params = cmd.getParameters();
        if (params.length < 4) return;

        String targetName = params[1];
        String fighterName = params[2]; // Nombre del guerrero atacante
        String attackType = params[3];

        Player target = findPlayer(targetName);
        if (target == null) {
            sendSystemMessage(attacker, "Objetivo no encontrado.");
            return;
        }

        // Validación básica de luchador
        Fighter attFighter = attacker.getFighterByName(fighterName);
        // Nota: Si da error de "muerto o no existe", revisa las comillas en el nombre al enviar el comando

        IAttackStrategy strategy = null;

        // Selector de Estrategia
        if (attackType.contains("VOLCANO") || attackType.contains("FIRE")) strategy = new FireAttack();
        else if (attackType.contains("KRAKEN")) strategy = new KrakenAttack();
        else if (attackType.contains("TRIDENT")) strategy = new TridentAttack();
        // ... agregar resto de estrategias ...

        if (strategy != null) {
            String[] attackParams = extractAttackParams(params);

            // 1. EJECUTAR EN EL MAPA DEL ENEMIGO
            List<String> logs = strategy.execute(target.getMap(), attackParams);

            // 2. NOTIFICAR
            if (logs.isEmpty()) {
                // Si la estrategia no retornó logs, mandamos uno genérico para confirmar que pasó algo
                server.broadcast(new CommandMessage(new String[]{"MESSAGE", "Ataque " + attackType + " ejecutado por " + attacker.getName()}));
            } else {
                for (String log : logs) {
                    server.broadcast(new CommandMessage(new String[]{"MESSAGE", log}));
                }
            }

            // 3. SINCRONIZAR VISUALMENTE (AQUÍ ESTABA EL FALLO)
            syncMapChanges(target);

            checkWinCondition();
            // 3. Si el juego sigue, pasar turno
            if (isGameRunning) {
                nextTurn();
            }
        } else {
            sendSystemMessage(attacker, "Tipo de ataque no implementado: " + attackType);
        }
    }

    // --- MÉTODOS DE COMUNICACIÓN Y SINCRONIZACIÓN (CRÍTICOS) ---

    /**
     * Construye el array de argumentos COMPLETO para UPDATE_CELL.
     * Incluye los flags visuales (volcán, remolino, etc).
     */
    private String[] createCellArgs(int x, int y, Cell c, String ownerName) {
        return new String[] {
                "UPDATE_CELL",
                String.valueOf(x),
                String.valueOf(y),
                String.valueOf(c.getHealth()),
                String.valueOf(c.isDestroyed()),
                ownerName,
                (c.getOwnerFighterName() == null ? "null" : c.getOwnerFighterName()),
                // FLAGS VISUALES QUE FALTABAN:
                String.valueOf(c.hasVolcano()),    // param 7
                String.valueOf(c.hasWhirlpool()),  // param 8
                String.valueOf(c.isRadioactive()), // param 9
                String.valueOf(c.hasKraken())      // param 10
        };
    }

    private void syncMapChanges(Player targetPlayer) {
        Cell[][] grid = targetPlayer.getMap().getGrid();
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 30; j++) {
                Cell c = grid[i][j];
                // Enviamos actualización si cambió la vida O TIENE ALGÚN ESTADO VISUAL
                if(c.getHealth() < 100 || c.isDestroyed() || c.hasVolcano() || c.hasWhirlpool()) {
                    String[] args = createCellArgs(i, j, c, targetPlayer.getName());
                    server.broadcast(new CommandUpdateCell(args));
                }
            }
        }
    }

    private void sendInitialMapDataToAll(Player playerWithOwner) {
        Cell[][] grid = playerWithOwner.getMap().getGrid();
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 30; j++) {
                Cell c = grid[i][j];
                if (c.getOwnerFighterName() != null) {
                    String[] args = createCellArgs(i, j, c, playerWithOwner.getName());
                    server.broadcast(new CommandUpdateCell(args));
                }
            }
        }
    }

    private void sendMapOfPlayerToTarget(Player mapOwner, Player targetRecipient) {
        Cell[][] grid = mapOwner.getMap().getGrid();
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 30; j++) {
                Cell c = grid[i][j];
                if (c.getOwnerFighterName() != null) {
                    String[] args = createCellArgs(i, j, c, mapOwner.getName());
                    server.sendToPrivate(targetRecipient.getName(), new CommandUpdateCell(args));
                }
            }
        }
    }

    // --- UTILIDADES ---

    private void notifyTurn() {
        Player p = players.get(currentTurnIndex);
        server.sendToPrivate(p.getName(), new CommandYourTurn(new String[]{"YOUR_TURN"}));
    }

    private void nextTurn() {
        currentTurnIndex = (currentTurnIndex + 1) % players.size();
        Player next = players.get(currentTurnIndex);
        server.broadcast(new CommandMessage(new String[]{"MESSAGE", "Turno de: " + next.getName()}));
        notifyTurn();
    }

    public boolean isPlayerTurn(Player player) {
        if (!isGameRunning) return false;
        return players.get(currentTurnIndex).equals(player);
    }

    public Player findPlayer(String name) {
        for (Player p : players) if (p.getName().equalsIgnoreCase(name)) return p;
        return null;
    }

    private void sendSystemMessage(Player p, String msg) {
        server.sendToPrivate(p.getName(), new CommandMessage(new String[]{"MESSAGE", "[SYS]: " + msg}));
    }

    private String[] extractAttackParams(String[] original) {
        // El comando es: [0]ATTACK [1]Target [2]Fighter [3]AttackType [4]Arg1 ...
        // Las estrategias esperan recibir: [0]AttackType [1]Arg1 ...
        if (original.length <= 3) return new String[]{};

        String[] res = new String[original.length - 3];
        System.arraycopy(original, 3, res, 0, res.length);
        return res;
    }

    private void checkWinCondition() {
        List<Player> alivePlayers = new ArrayList<>();

        for (Player p : players) {
            boolean isAlive = false;
            // Verificar si tiene al menos una celda viva o luchador vivo
            Cell[][] grid = p.getMap().getGrid();
            for (int i = 0; i < CivilizationMap.ROWS; i++) {
                for (int j = 0; j < CivilizationMap.COLS; j++) {
                    if (!grid[i][j].isDestroyed() && grid[i][j].getOwnerFighterName() != null) {
                        isAlive = true;
                        break;
                    }
                }
                if (isAlive) break;
            }

            if (isAlive) {
                alivePlayers.add(p);
            } else {
                // Avisar que murió si no se había avisado antes
                if (p.isReady()) { // Usamos isReady como flag de "estaba jugando"
                    server.broadcast(new CommandMessage(new String[]{"MESSAGE", "¡LA CIVILIZACIÓN DE " + p.getName() + " HA CAÍDO!"}));
                    p.setReady(false); // Lo marcamos como fuera
                }
            }
        }

        // Si queda solo 1 (o 0), termina el juego
        if (alivePlayers.size() == 1 && isGameRunning) {
            Player winner = alivePlayers.get(0);
            server.broadcast(new CommandMessage(new String[]{"MESSAGE", "*********************************"}));
            server.broadcast(new CommandMessage(new String[]{"MESSAGE", "   ¡VICTORIA PARA " + winner.getName().toUpperCase() + "!   "}));
            server.broadcast(new CommandMessage(new String[]{"MESSAGE", "*********************************"}));
            isGameRunning = false;
        }

    }
}