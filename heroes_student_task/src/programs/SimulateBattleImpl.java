package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SimulateBattle;
import com.battle.heroes.army.programs.PrintBattleLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private final PrintBattleLog printBattleLog;

    // Конструктор по умолчанию
    public SimulateBattleImpl() {
        this.printBattleLog = (attacker, target) -> {};
    }

    // Конструктор для передачи логгера
    public SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> allUnits = new ArrayList<>();
        allUnits.addAll(playerArmy.getUnits());
        allUnits.addAll(computerArmy.getUnits());

        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {
            allUnits.sort(Comparator.comparingInt(u -> -u.getBaseAttack()));

            for (Unit unit : allUnits) {
                if (!unit.isAlive()) continue;
                Unit target = unit.getProgram().attack();
                if (target != null && target.isAlive()) {
                    printBattleLog.printBattleLog(unit, target);
                }
            }

            allUnits.removeIf(u -> !u.isAlive());
            Thread.sleep(50);
        }
    }

    private boolean hasAliveUnits(Army army) {
        for (Unit u : army.getUnits()) {
            if (u.isAlive()) return true;
        }
        return false;
    }
}
