package diblo.oceanica.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cell implements Serializable {
    private int x, y;
    private double health = 100.0;
    private String ownerName;
    private String ownerFighterName;

    // Estados visuales
    private boolean hasVolcano = false;
    private boolean hasWhirlpool = false;
    private boolean isRadioactive = false;
    private boolean hasKraken = false;
    private boolean isDestroyed = false;

    // Bitácora de la celda
    private List<String> attackLog;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.attackLog = new ArrayList<>();
    }

    // --- MÉTODO CLAVE QUE FALTABA ---
    public void receiveDamage(double damage, String attackName) {
        if (isDestroyed) return;

        this.health -= damage;
        this.attackLog.add("Ataque: " + attackName + " (" + damage + "%)");

        if (this.health <= 0) {
            this.health = 0;
            this.isDestroyed = true;
            this.attackLog.add("DESTRUIDA");
        }
    }

    // --- GETTERS Y SETTERS ---
    public void setOwnerFighterName(String name) { this.ownerFighterName = name; }
    public String getOwnerFighterName() { return this.ownerFighterName; }
    public void setOwnerName(String name) { this.ownerName = name; }
    public String getOwnerName() { return this.ownerName; }

    public int getX() { return x; }
    public int getY() { return y; }
    public double getHealth() { return health; }

    public void setHealth(double h) {
        this.health = h;
        if(this.health <= 0) { this.health = 0; this.isDestroyed = true; }
    }

    public boolean isDestroyed() { return isDestroyed; }
    public boolean hasVolcano() { return hasVolcano; }
    public void setHasVolcano(boolean v) { this.hasVolcano = v; }
    public boolean hasWhirlpool() { return hasWhirlpool; }
    public void setHasWhirlpool(boolean w) { this.hasWhirlpool = w; }
    public boolean isRadioactive() { return isRadioactive; }
    public void setRadioactive(boolean r) { this.isRadioactive = r; }
    public boolean hasKraken() { return hasKraken; }
    public void setHasKraken(boolean k) { this.hasKraken = k; }
}