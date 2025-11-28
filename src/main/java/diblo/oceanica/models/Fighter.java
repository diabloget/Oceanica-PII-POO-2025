package diblo.oceanica.models;

import java.io.Serializable;

public class Fighter implements Serializable {
    private String name;
    private String imageName; // Nombre del archivo, ej: "manta.png"
    private double populationPercentage;
    private String attackGroup;

    // Stats (Valores: 100, 75, 50)
    private int power;
    private int resistance;
    private int sanity;

    private boolean isAlive = true;

    public Fighter(String name, String imageName, double percentage, String attackGroup, int power, int resistance, int sanity) {
        this.name = name;
        this.imageName = imageName;
        this.populationPercentage = percentage;
        this.attackGroup = attackGroup;
        this.power = power;
        this.resistance = resistance;
        this.sanity = sanity;
    }

    // Getters
    public String getName() { return name; }
    public String getImageName() { return imageName; }
    public double getPopulationPercentage() { return populationPercentage; }
    public int getPower() { return power; }
    public int getResistance() { return resistance; }
    public int getSanity() { return sanity; }
    public boolean isAlive() { return isAlive; }
    public void setAlive(boolean alive) { isAlive = alive; }

    public String getAttackGroup() {
        return attackGroup;
    }

    @Override
    public String toString() {
        return name + " (" + populationPercentage + "%)";
    }
}