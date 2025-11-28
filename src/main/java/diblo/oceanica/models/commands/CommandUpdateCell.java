package diblo.oceanica.models.commands;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.servidor.ThreadServidor;

public class CommandUpdateCell extends Command {

    // args esperados:
    // [1]x, [2]y, [3]health, [4]destroyed, [5]owner, [6]fighter,
    // [7]volcano, [8]whirlpool, [9]radioactive, [10]kraken
    public CommandUpdateCell(String[] args) {
        super(CommandType.UPDATE_CELL, args);
    }

    @Override
    public void processForServer(ThreadServidor threadServidor) { }

    @Override
    public void processInClient(Client client) {
        try {
            String[] p = getParameters();

            int x = Integer.parseInt(p[1]);
            int y = Integer.parseInt(p[2]);
            double health = Double.parseDouble(p[3]);
            boolean isDestroyed = Boolean.parseBoolean(p[4]);
            String owner = p[5];
            String fighterName = (p.length > 6 && !p[6].equals("null")) ? p[6] : null;

            // --- ESTO ES LO QUE SUELE FALTAR ---
            boolean v = p.length > 7 && Boolean.parseBoolean(p[7]);
            boolean w = p.length > 8 && Boolean.parseBoolean(p[8]);
            boolean r = p.length > 9 && Boolean.parseBoolean(p[9]);
            boolean k = p.length > 10 && Boolean.parseBoolean(p[10]);
            // ------------------------------------

            client.getApp().updateMapCell(x, y, health, isDestroyed, owner, fighterName, v, w, r, k);

        } catch (Exception e) {
            // Si ves este mensaje en la consola (NetBeans/IntelliJ), es que falta actualizar este archivo
            System.out.println("Error UpdateCell: " + e.getMessage());
        }
    }
}