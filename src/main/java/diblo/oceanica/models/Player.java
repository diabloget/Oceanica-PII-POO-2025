package diblo.oceanica.models;

import diblo.oceanica.servidor.ThreadServidor;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Player implements Serializable {
    private String name;
    private transient ThreadServidor connection; // No serializar el hilo/socket
    private List<Fighter> fighters;
    private CivilizationMap map;
    private boolean isReady = false;
    private boolean hasLost = false;

    public Player(String name, ThreadServidor connection) {
        this.name = name;
        this.connection = connection;
        this.fighters = new ArrayList<>();
        this.map = new CivilizationMap();
    }

    public void addFighter(Fighter f) {
        if (fighters.size() < 3) {
            fighters.add(f);
        }
    }

    // Distribuye las celdas según el porcentaje del luchador [cite: 23, 24]
    public void distributeCells() {
        int totalCells = 20 * 30; // 600 casillas
        Random rand = new Random();
        Cell[][] grid = map.getGrid();

        for (Fighter fighter : fighters) {
            int cellsToAssign = (int) ((fighter.getPopulationPercentage() / 100.0) * totalCells);
            int assigned = 0;

            // Algoritmo simple: Asignación aleatoria de celdas vacías
            while (assigned < cellsToAssign) {
                int r = rand.nextInt(20);
                int c = rand.nextInt(30);

                if (grid[r][c].getOwnerFighterName() == null) {
                    grid[r][c].setOwnerFighterName(fighter.getName());
                    grid[r][c].setOwnerName(this.name);
                    assigned++;
                }
            }
        }
    }

    public Fighter getFighterByName(String name) {
        for (Fighter f : fighters) {
            if (f.getName().equalsIgnoreCase(name)) {
                return f;
            }
        }
        return null;
    }

    // Getters y Setters
    public String getName() { return name; }
    public ThreadServidor getConnection() { return connection; }
    public boolean isReady() { return isReady; }
    public void setReady(boolean ready) { isReady = ready; }
    public CivilizationMap getMap() { return map; }
    public List<Fighter> getFighters() { return fighters; }
}