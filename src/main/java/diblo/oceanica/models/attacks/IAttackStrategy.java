package diblo.oceanica.models.attacks;

import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public interface IAttackStrategy {
    // Retorna una lista de Strings describiendo qué pasó, para el log
    List<String> execute(CivilizationMap targetMap, String[] params);
}