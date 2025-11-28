package diblo.oceanica.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CivilizationMap implements Serializable {
    public static final int ROWS = 20;
    public static final int COLS = 30;
    private Cell[][] grid;

    public CivilizationMap() {
        grid = new Cell[ROWS][COLS];
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }
    }

    // ... (Mantén distributePopulation y getGrid igual que antes) ...
    public void distributePopulation(List<Fighter> fighters) {
        int totalCells = ROWS * COLS;
        Random rand = new Random();
        for(int i=0; i<ROWS; i++) for(int j=0; j<COLS; j++) grid[i][j] = new Cell(i, j);

        for (Fighter fighter : fighters) {
            int cellsForFighter = (int) ((fighter.getPopulationPercentage() / 100.0) * totalCells);
            int assigned = 0;
            while (assigned < cellsForFighter) {
                int r = rand.nextInt(ROWS);
                int c = rand.nextInt(COLS);
                if (grid[r][c].getOwnerFighterName() == null) {
                    grid[r][c].setOwnerFighterName(fighter.getName());
                    grid[r][c].setOwnerName("PENDIENTE");
                    assigned++;
                }
            }
        }
        // Relleno final
        for(int i=0; i<ROWS; i++) for(int j=0; j<COLS; j++)
            if(grid[i][j].getOwnerFighterName()==null && !fighters.isEmpty())
                grid[i][j].setOwnerFighterName(fighters.get(0).getName());
    }
    // ...

    public Cell getCell(int r, int c) {
        if(r >= 0 && r < ROWS && c >= 0 && c < COLS) return grid[r][c];
        return null;
    }

    public Cell[][] getGrid() { return grid; }

    // --- MÉTODOS NUEVOS PARA ESTRATEGIAS AVANZADAS ---

    public boolean hasActiveVolcano() {
        for(int i=0; i<ROWS; i++)
            for(int j=0; j<COLS; j++)
                if (grid[i][j].hasVolcano()) return true;
        return false;
    }

    public List<Cell> getVolcanoCells() {
        List<Cell> list = new ArrayList<>();
        for(int i=0; i<ROWS; i++)
            for(int j=0; j<COLS; j++)
                if (grid[i][j].hasVolcano()) list.add(grid[i][j]);
        return list;
    }

    public boolean hasActiveWhirlpool() {
        for(int i=0; i<ROWS; i++)
            for(int j=0; j<COLS; j++)
                if (grid[i][j].hasWhirlpool()) return true;
        return false;
    }

    public List<Cell> getWhirlpoolCells() {
        List<Cell> list = new ArrayList<>();
        for(int i=0; i<ROWS; i++)
            for(int j=0; j<COLS; j++)
                if (grid[i][j].hasWhirlpool()) list.add(grid[i][j]);
        return list;
    }
}