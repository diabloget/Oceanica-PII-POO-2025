package diblo.oceanica.models.attacks;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TelepathyAttack implements IAttackStrategy {

    @Override
    public List<String> execute(CivilizationMap targetMap, String[] params) {
        List<String> log = new ArrayList<>();
        String subType = params[0].toUpperCase();
        Random rand = new Random();
        int rows = CivilizationMap.ROWS;
        int cols = CivilizationMap.COLS;

        switch (subType) {
            case "CARDUMEN": // 100-300 peces, 33% daño c/u
                int fishCount = rand.nextInt(201) + 100; // 100 a 300
                log.add("Cardumen liberado: " + fishCount + " peces atacando.");
                for (int i = 0; i < fishCount; i++) {
                    int r = rand.nextInt(rows);
                    int c = rand.nextInt(cols);
                    Cell cell = targetMap.getCell(r, c);
                    if (!cell.isDestroyed()) {
                        cell.receiveDamage(33.0, "Pez");
                    }
                }
                break;

            case "SHARK_ATTACK": // 4 esquinas, radio 1-10
                log.add("¡Ataque de Tiburones en las 4 esquinas!");
                int[] cornersR = {0, 0, rows - 1, rows - 1};
                int[] cornersC = {0, cols - 1, 0, cols - 1};

                for(int k=0; k<4; k++) {
                    int radius = rand.nextInt(10) + 1;
                    damageArea(targetMap, cornersR[k], cornersC[k], radius, 100, "Tiburón");
                }
                break;

            case "PULP": // 20-50 pulpos, 8 tentáculos c/u. 4 hits = destrucción.
                int octoCount = rand.nextInt(31) + 20;
                log.add("Invasión de " + octoCount + " Pulpos.");
                // Simulamos ataques individuales. 25% daño por tentáculo.
                // Si caen 4 tentáculos (4 * 25% = 100%), se destruye.
                for(int i=0; i<octoCount; i++) {
                    for(int t=0; t<8; t++) { // 8 tentáculos
                        int r = rand.nextInt(rows);
                        int c = rand.nextInt(cols);
                        targetMap.getCell(r, c).receiveDamage(25.0, "Tentáculo Pulpo");
                    }
                }
                break;
        }
        return log;
    }

    private void damageArea(CivilizationMap map, int cx, int cy, int r, double dmg, String name) {
        for (int i = cx - r; i <= cx + r; i++) {
            for (int j = cy - r; j <= cy + r; j++) {
                Cell c = map.getCell(i, j);
                if (c != null && !c.isDestroyed()) {
                    c.receiveDamage(dmg, name);
                }
            }
        }
    }
}