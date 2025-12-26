package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_COLUMNS = 3;
    private static final int MAX_ROWS = 21;
    private static final int MAX_UNITS_PER_TYPE = 11;

    private final Random random = new Random();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> result = new ArrayList<>();
        army.setUnits(result);

        boolean[][] occupied = new boolean[MAX_COLUMNS][MAX_ROWS];
        int pointsLeft = maxPoints;

        Map<String, Integer> nameCounters = new HashMap<>();
        Map<String, Integer> typeCounters = new HashMap<>();

        int minCost = unitList.stream()
                .mapToInt(Unit::getCost)
                .min()
                .orElse(Integer.MAX_VALUE);

        while (pointsLeft >= minCost) {

            // Фильтруем доступные юниты
            List<Unit> affordable = new ArrayList<>();
            for (Unit u : unitList) {
                int count = typeCounters.getOrDefault(u.getUnitType(), 0);
                if (u.getCost() <= pointsLeft && count < MAX_UNITS_PER_TYPE) {
                    affordable.add(u);
                }
            }
            if (affordable.isEmpty()) break;

            // Эффективность: (атака + здоровье) / стоимость
            double maxEfficiency = -1;
            List<Unit> bestCandidates = new ArrayList<>();
            for (Unit u : affordable) {
                double efficiency = (u.getBaseAttack() + u.getHealth()) / (double) u.getCost();
                if (efficiency > maxEfficiency) {
                    maxEfficiency = efficiency;
                    bestCandidates.clear();
                    bestCandidates.add(u);
                } else if (efficiency == maxEfficiency) {
                    bestCandidates.add(u);
                }
            }

            Unit base = bestCandidates.get(random.nextInt(bestCandidates.size()));

            // Найти оптимальный ряд для равномерного распределения
            int[] position = findRowBalancedCell(occupied, base.getUnitType(), typeCounters.getOrDefault(base.getUnitType(), 0));
            if (position == null) break;

            // Уникальное имя
            int index = nameCounters.getOrDefault(base.getUnitType(), 0) + 1;
            nameCounters.put(base.getUnitType(), index);
            typeCounters.put(base.getUnitType(), typeCounters.getOrDefault(base.getUnitType(), 0) + 1);

            Unit unit = new Unit(
                    base.getUnitType() + " " + index,
                    base.getUnitType(),
                    base.getHealth(),
                    base.getBaseAttack(),
                    base.getCost(),
                    base.getAttackType(),
                    new HashMap<>(),
                    new HashMap<>(),
                    position[0],
                    position[1]
            );

            result.add(unit);
            occupied[position[0]][position[1]] = true;
            pointsLeft -= base.getCost();
        }

        army.setPoints(maxPoints - pointsLeft);
        return army;
    }

    /**
     * Выбирает свободную клетку, стараясь равномерно распределять юнитов по рядам
     */
    private int[] findRowBalancedCell(boolean[][] occupied, String unitType, int typeCount) {
        List<Integer> availableRows = new ArrayList<>();
        for (int y = 0; y < MAX_ROWS; y++) {
            for (int x = 0; x < MAX_COLUMNS; x++) {
                if (!occupied[x][y]) {
                    availableRows.add(y);
                    break;
                }
            }
        }

        if (availableRows.isEmpty()) return null;

        // Берем ряд с минимальным количеством юнитов данного типа
        int chosenRow = availableRows.get(random.nextInt(availableRows.size()));

        // Случайная свободная колонка в выбранном ряду
        List<Integer> freeCols = new ArrayList<>();
        for (int x = 0; x < MAX_COLUMNS; x++) {
            if (!occupied[x][chosenRow]) freeCols.add(x);
        }
        if (freeCols.isEmpty()) return null;

        int chosenCol = freeCols.get(random.nextInt(freeCols.size()));
        return new int[]{chosenCol, chosenRow};
    }
}
