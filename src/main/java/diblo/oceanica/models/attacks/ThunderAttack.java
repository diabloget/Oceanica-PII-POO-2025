package diblo.oceanica.models.attacks;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ThunderAttack implements IAttackStrategy {

    @Override
    public List<String> execute(CivilizationMap targetMap, String[] params) {
        List<String> log = new ArrayList<>();
        String subType = params[0].toUpperCase();
        Random rand = new Random();

        switch (subType) {
            case "THUNDER_RAIN": // 100 rayos, 10-20% daño
                log.add("Lluvia de Rayos iniciada.");
                for (int i = 0; i < 100; i++) {
                    int r = rand.nextInt(CivilizationMap.ROWS);
                    int c = rand.nextInt(CivilizationMap.COLS);
                    double dmg = 10 + rand.nextInt(11); // 10 a 20
                    targetMap.getCell(r, c).receiveDamage(dmg, "Rayo");
                }
                break;

            case "POSEIDON_THUNDERS": // 5-10 rayos con onda expansiva (radio 2-10)
                int count = rand.nextInt(6) + 5;
                log.add("Rayos de Poseidón lanzados: " + count);
                for(int i=0; i<count; i++) {
                    int r = rand.nextInt(CivilizationMap.ROWS);
                    int c = rand.nextInt(CivilizationMap.COLS);
                    int radius = rand.nextInt(9) + 2; // 2-10
                    damageArea(targetMap, r, c, radius, 100, "Onda Poseidón");
                }
                break;

            case "EEL_ATTACK": // 25-100 anguilas, 1-10 descargas de 10%
                int eels = rand.nextInt(76) + 25;
                log.add("Ataque de " + eels + " Anguilas eléctricas.");
                for(int i=0; i<eels; i++) {
                    int shocks = rand.nextInt(10) + 1;
                    int r = rand.nextInt(CivilizationMap.ROWS);
                    int c = rand.nextInt(CivilizationMap.COLS);
                    // Aplica todas las descargas a la misma celda o dispersas?
                    // PDF: "a la casilla donde ataca". Asumimos 1 celda por anguila.
                    double totalDmg = shocks * 10.0;
                    targetMap.getCell(r, c).receiveDamage(totalDmg, "Anguila ("+shocks+" descargas)");
                }
                break;
        }
        return log;
    }

    private void damageArea(CivilizationMap map, int cx, int cy, int r, double dmg, String name) {
        for (int i = cx - r; i <= cx + r; i++) {
            for (int j = cy - r; j <= cy + r; j++) {
                Cell c = map.getCell(i, j);
                if (c != null && !c.isDestroyed()) c.receiveDamage(dmg, name);
            }
        }
    }
}