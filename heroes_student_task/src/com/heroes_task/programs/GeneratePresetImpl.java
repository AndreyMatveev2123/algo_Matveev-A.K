package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int COLUMNS = 3;
    private static final int HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>();
        for (Unit type : unitList) {
            if (type.getCost() > 0) types.add(type);
        }
        types.sort(this::compareEfficiency);

        List<Unit> units = new ArrayList<>();
        Map<String, Integer> counts = new HashMap<>();
        int spent = 0;
        for (Unit type : types) {
            String name = type.getUnitType();
            int count = counts.getOrDefault(name, 0);
            while (count < TYPE_LIMIT && units.size() < COLUMNS * HEIGHT && type.getCost() <= maxPoints - spent) {
                count++;
                int index = units.size();
                units.add(new Unit(name + " " + count, name, type.getHealth(), type.getBaseAttack(),
                        type.getCost(), type.getAttackType(), copy(type.getAttackBonuses()),
                        copy(type.getDefenceBonuses()), COLUMNS - 1 - index / HEIGHT, index % HEIGHT));
                spent += type.getCost();
            }
            counts.put(name, count);
        }
        Army army = new Army(units);
        army.setPoints(spent);
        return army;
    }

    private int compareEfficiency(Unit a, Unit b) {
        int result = Long.compare((long) b.getBaseAttack() * a.getCost(),
                                  (long) a.getBaseAttack() * b.getCost());
        if (result != 0) return result;
        return Long.compare((long) b.getHealth() * a.getCost(), (long) a.getHealth() * b.getCost());
    }

    private Map<String, Double> copy(Map<String, Double> bonuses) {
        return bonuses == null ? new HashMap<>() : new HashMap<>(bonuses);
    }
}
