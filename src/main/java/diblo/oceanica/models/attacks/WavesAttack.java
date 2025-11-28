package diblo.oceanica.models.attacks;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WavesAttack implements IAttackStrategy {

    @Override
    public List<String> execute(CivilizationMap targetMap, String[] params) {
        List<String> log = new ArrayList<>();
        String subType = params[0].toUpperCase();
        Random rand = new Random();

        switch (subType) {
            case "SWIRL_RAISING": // Crear remolino radio 2-10
                int r = rand.nextInt(9) + 2;
                int x = Integer.parseInt(params[1]); // Coord usuario
                int y = Integer.parseInt(params[2]);

                log.add("Remolino creado en ("+x+","+y+") Radio: " + r);
                createSwirl(targetMap, x, y, r);
                break;

            case "SEND_HUMAN_GARBAGE": // Requiere remolino. 10xRadio basura. 25% daño.
                // Asumimos que se seleccionó un remolino válido o se toma uno al azar
                // Simplificación: Tira basura al azar basada en un radio "virtual" de 5
                int tons = 10 * 5;
                log.add("Lanzando " + tons + " toneladas de basura humana.");
                for(int i=0; i<tons; i++) {
                    int rx = rand.nextInt(CivilizationMap.ROWS);
                    int ry = rand.nextInt(CivilizationMap.COLS);
                    Cell c = targetMap.getCell(rx, ry);
                    c.receiveDamage(25.0, "Basura");
                    if(rand.nextBoolean()) c.setRadioactive(true); // 50% prob radioactivo
                }
                break;

            case "RADIOACTIVE_RUSH": // Activa basura radioactiva. 1-10 segs, 10% x seg.
                int seconds = rand.nextInt(10) + 1;
                double totalDmg = seconds * 10.0;
                log.add("Residuos radioactivos activos por " + seconds + " segundos.");

                for(int i=0; i<CivilizationMap.ROWS; i++) {
                    for(int j=0; j<CivilizationMap.COLS; j++) {
                        Cell c = targetMap.getCell(i, j);
                        if(c.isRadioactive() && !c.isDestroyed()) {
                            c.receiveDamage(totalDmg, "Radiación");
                        }
                    }
                }
                break;
        }
        return log;
    }

    private void createSwirl(CivilizationMap map, int cx, int cy, int r) {
        for (int i = cx - r; i <= cx + r; i++) {
            for (int j = cy - r; j <= cy + r; j++) {
                Cell c = map.getCell(i, j);
                if (c != null) {
                    c.receiveDamage(100, "Remolino");
                    c.setHasWhirlpool(true); // Marca visual
                }
            }
        }
    }
}