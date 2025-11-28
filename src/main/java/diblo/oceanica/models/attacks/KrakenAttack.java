package diblo.oceanica.models.attacks;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KrakenAttack implements IAttackStrategy {

    @Override
    public List<String> execute(CivilizationMap targetMap, String[] params) {
        List<String> log = new ArrayList<>();
        if (params.length == 0) return log;

        // 1. Ajuste inteligente de índices
        int idx = 0;
        String subType = params[0].toUpperCase();

        // Si el primer param es el nombre del GRUPO, lo saltamos
        if (subType.equals("KRAKEN") || subType.equals("RELEASE_THE_KRAKEN")) {
            if (params.length > 1) {
                subType = params[1].toUpperCase();
                idx = 1; // Desplazamos el índice de lectura de argumentos
            } else {
                log.add("Falta especificar el ataque (Tentaculos, Breath, Release).");
                return log;
            }
        }

        Random rand = new Random();

        if (subType.contains("RELEASE")) { // RELEASE_THE_KRAKEN (Move)
            // Args esperados: x, y (en idx+1, idx+2)
            if (params.length < idx + 3) {
                log.add("Faltan coordenadas para Kraken Release.");
                return log;
            }

            int cx = Integer.parseInt(params[idx + 1]);
            int cy = Integer.parseInt(params[idx + 2]);
            int r = rand.nextInt(9) + 1; // Radio 1-9

            log.add("¡EL KRAKEN HA SIDO LIBERADO! Centro: ("+cx+","+cy+") Radio: " + r);

            for (int i = cx - r; i <= cx + r; i++) {
                for (int j = cy - r; j <= cy + r; j++) {
                    if (i >= 0 && i < CivilizationMap.ROWS && j >= 0 && j < CivilizationMap.COLS) {
                        Cell c = targetMap.getCell(i, j);
                        c.receiveDamage(100.0, "Kraken");
                        c.setHasKraken(true);
                    }
                }
            }
        }
        else if (subType.contains("TENTACULOS")) {
            // Args: x1 y1 x2 y2 x3 y3
            for(int k = idx + 1; k < params.length; k += 2) {
                if(k+1 < params.length) {
                    int tx = Integer.parseInt(params[k]);
                    int ty = Integer.parseInt(params[k+1]);
                    Cell c = targetMap.getCell(tx, ty);
                    if(c != null) {
                        c.receiveDamage(100.0, "Tentáculo");
                        c.setHasKraken(true); // Marca visual pequeña
                    }
                }
            }
            log.add("Tentáculos emergieron atacando múltiples puntos.");
        }
        else if (subType.contains("BREATH")) {
            // Lógica de aliento (Línea)
            if (params.length < idx + 3) return log;
            int bx = Integer.parseInt(params[idx + 1]);
            int by = Integer.parseInt(params[idx + 2]);
            String dir = (params.length > idx + 3) ? params[idx + 3].toUpperCase() : "RIGHT";

            int length = rand.nextInt(8) + 1;
            log.add("Kraken Breath hacia " + dir + " con fuerza " + length);

            for(int k=0; k<length; k++) {
                int tx = bx, ty = by;
                if(dir.equals("UP")) tx -= k;
                else if(dir.equals("DOWN")) tx += k;
                else if(dir.equals("LEFT")) ty -= k;
                else ty += k; // RIGHT

                Cell c = targetMap.getCell(tx, ty);
                if(c != null) {
                    c.receiveDamage(100.0, "Aliento Tóxico");
                    c.setRadioactive(true); // Efecto visual verde
                }
            }
        }

        return log;
    }
}