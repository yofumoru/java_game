package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitable = new ArrayList<>();

        // Проходим по каждому ряду
        for (List<Unit> row : unitsByRow) {
            for (int i = 0; i < row.size(); i++) {
                Unit unit = row.get(i);
                if (!unit.isAlive()) continue;

                // Юнит атакующей армии смотрит на левую или правую сторону в зависимости от флага
                if (isLeftArmyTarget) {
                    // Подходит, если справа нет юнита
                    boolean blocked = (i < row.size() - 1) && row.get(i + 1).isAlive();
                    if (!blocked) suitable.add(unit);
                } else {
                    // Подходит, если слева нет юнита
                    boolean blocked = (i > 0) && row.get(i - 1).isAlive();
                    if (!blocked) suitable.add(unit);
                }
            }
        }

        return suitable;
    }
}
