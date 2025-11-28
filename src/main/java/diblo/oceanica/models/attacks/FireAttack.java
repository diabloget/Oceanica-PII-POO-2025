package diblo.oceanica.models.attacks;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FireAttack implements IAttackStrategy {

    @Override
    public List<String> execute(CivilizationMap targetMap, String[] params) {
        List<String> log = new ArrayList<>();
        // params[0] es el nombre del ataque (ej: VOLCANO_RAISING)
        if (params.length == 0) return log;

        String subType = params[0].toUpperCase();
        int rows = CivilizationMap.ROWS;
        int cols = CivilizationMap.COLS;
        Random rand = new Random();

        if (subType.equals("VOLCANO_RAISING")) {
            // Parametros esperados: [1]x, [2]y
            // EL RADIO YA NO ES PARAMETRO, ES ALEATORIO (1-10) SEGÚN PDF
            if (params.length < 3) {
                log.add("Fallo: Faltan coordenadas para Volcán.");
                return log;
            }

            int cx = Integer.parseInt(params[1]);
            int cy = Integer.parseInt(params[2]);

            // REGLA PDF: Radio aleatorio entre 1 y 10
            int r = rand.nextInt(10) + 1;

            log.add("CRITICO: Volcán surgió en (" + cx + "," + cy + ") con radio " + r);

            for (int i = cx - r; i <= cx + r; i++) {
                for (int j = cy - r; j <= cy + r; j++) {
                    if (i >= 0 && i < rows && j >= 0 && j < cols) {
                        Cell c = targetMap.getCell(i, j);
                        if (!c.isDestroyed()) {
                            c.receiveDamage(100.0, "Lava Volcánica");
                        }
                        // Marca visual para el cliente
                        c.setHasVolcano(true);
                    }
                }
            }
        }
        else if (subType.equals("VOLCANO_EXPLOSION")) {
            // REGLA PDF: Piedras = 10 veces el tamaño del volcán.
            // Simplificación: 20 piedras aleatorias
            int count = 20;
            log.add("Erupción: " + count + " piedras lanzadas.");

            for(int k=0; k<count; k++) {
                int rx = rand.nextInt(rows);
                int ry = rand.nextInt(cols);
                Cell c = targetMap.getCell(rx, ry);
                c.receiveDamage(20.0, "Piedra Magmática"); // 20% daño según PDF
            }
        }

        return log;
    }
}