package diblo.oceanica.ui;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

public class MapPanel extends Canvas {
    private CivilizationMap map;
    private final int CELL_SIZE = 15;
    private boolean isOwnMap;

    public MapPanel(boolean isOwnMap) {
        super(30 * 15, 20 * 15);
        this.isOwnMap = isOwnMap;
        map = new CivilizationMap();
        draw();
    }

    public void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.BLACK); // Fondo base
        gc.fillRect(0, 0, getWidth(), getHeight());

        Cell[][] grid = map.getGrid();
        for (int row = 0; row < CivilizationMap.ROWS; row++) {
            for (int col = 0; col < CivilizationMap.COLS; col++) {
                drawCell(gc, grid[row][col], col * CELL_SIZE, row * CELL_SIZE);
            }
        }
    }

    private void drawCell(GraphicsContext gc, Cell cell, int x, int y) {
        // 1. FONDO BASE (Agua o Destruido)
        if (cell.isDestroyed()) {
            gc.setFill(Color.DARKRED);
        } else {
            if (isOwnMap) {
                String fighter = cell.getOwnerFighterName();
                if (fighter == null) {
                    gc.setFill(Color.rgb(20, 20, 40));
                } else {
                    int hash = Math.abs(fighter.hashCode());
                    int type = hash % 3;
                    switch(type) {
                        case 0: gc.setFill(Color.web("#222222")); break;
                        case 1: gc.setFill(Color.web("#A0522D")); break; // Sienna (Tierra)
                        case 2: gc.setFill(Color.web("#1E90FF")); break; // Azul
                    }
                }
            } else {
                // Mapa enemigo: Niebla (Azul oscuro) o Naranja si fue golpeado pero no destruido
                if (cell.getHealth() < 100) gc.setFill(Color.ORANGE);
                else gc.setFill(Color.NAVY);
            }
        }

        // Relleno base
        gc.fillRect(x, y, CELL_SIZE - 1, CELL_SIZE - 1);

        // 2. CAPA DE ESTADOS (Aquí estaba el problema visual)
        // Dibujamos encima si tiene propiedades activas

        if (cell.hasVolcano()) {
            drawIcon(gc, "volcano.png", x, y, Color.RED, "V");
        }
        else if (cell.hasWhirlpool()) {
            drawIcon(gc, "whirlpool.png", x, y, Color.CYAN, "R");
        }
        else if (cell.hasKraken()) {
            drawIcon(gc, "kraken.png", x, y, Color.PURPLE, "K");
        }
        else if (cell.isRadioactive()) {
            drawIcon(gc, "radioactive.png", x, y, Color.LIME, "X");
        }
    }

    // Método blindado: Si no hay imagen, dibuja un círculo con letra
    private void drawIcon(GraphicsContext gc, String imgName, int x, int y, Color fallbackColor, String letter) {
        Image img = ImageLoader.getImage(imgName);
        if (img != null) {
            gc.drawImage(img, x, y, CELL_SIZE, CELL_SIZE);
        } else {
            // FALLBACK: Dibuja círculo si falla la imagen
            gc.setFill(fallbackColor);
            gc.fillOval(x + 2, y + 2, CELL_SIZE - 4, CELL_SIZE - 4);
            // Letra para identificar
            gc.setFill(Color.WHITE);
            gc.fillText(letter, x + 4, y + 12);
        }
    }

    public CivilizationMap getMap() { return map; }
}