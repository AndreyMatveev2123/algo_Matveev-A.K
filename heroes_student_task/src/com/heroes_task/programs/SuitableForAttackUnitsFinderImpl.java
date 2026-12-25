package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    private static final int HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        Unit[] front = new Unit[HEIGHT];
        for (List<Unit> column : unitsByRow) {
            for (Unit unit : column) {
                if (!unit.isAlive()) continue;
                int y = unit.getyCoordinate();
                if (y < 0 || y >= HEIGHT) continue;
                Unit current = front[y];
                int x = unit.getxCoordinate();
                if (current == null || (isLeftArmyTarget ? x > current.getxCoordinate()
                                                         : x < current.getxCoordinate())) {
                    front[y] = unit;
                }
            }
        }
        List<Unit> result = new ArrayList<>();
        for (Unit unit : front) {
            if (unit != null) result.add(unit);
        }
        return result;
    }
}
