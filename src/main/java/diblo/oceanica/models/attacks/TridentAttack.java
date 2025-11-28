package diblo.oceanica.models.attacks;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TridentAttack implements IAttackStrategy {

    @Override
    public List<String> execute(CivilizationMap targetMap, String[] params) {
        List<String> log = new ArrayList<>();
        String subType = params[0].toUpperCase();

        if (subType.equals("THREE_LINES")) {
            // Params: THREE_LINES x1 y1 x2 y2 x3 y3
            Random rand = new Random();
            for (int i = 1; i < params.length; i += 2) {
                int x = Integer.parseInt(params[i]);
                int y = Integer.parseInt(params[i+1]);

                // Dirección aleatoria y longitud aleatoria (1-4)
                int direction = rand.nextInt(4); // 0:up, 1:down, 2:left, 3:right
                int length = rand.nextInt(4) + 1;

                log.addAll(applyLineDamage(targetMap, x, y, direction, length));
            }
        }
        else if (subType.equals("THREE_NUMBERS")) {
            int multiplier = Integer.parseInt(params[1]);
            log.add("Ataque Numérico: Daño masivo aplicado a " + multiplier + " celdas.");
            // Aquí aplicarías daño aleatorio a 'multiplier' cantidad de celdas
        }
        return log;
    }

    private List<String> applyLineDamage(CivilizationMap map, int x, int y, int dirIdx, int len) {
        List<String> res = new ArrayList<>();
        int dx = 0, dy = 0;
        if (dirIdx == 0) dx = -1; else if (dirIdx == 1) dx = 1;
        else if (dirIdx == 2) dy = -1; else dy = 1;

        for (int i = 0; i < len; i++) {
            Cell c = map.getCell(x + (dx * i), y + (dy * i));
            if (c != null) {
                c.receiveDamage(100, "Tridente");
                res.add("Tridente impactó (" + c.getX() + "," + c.getY() + ")");
            }
        }
        return res;
    }
}