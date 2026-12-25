package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static com.heroes_task.programs.Fixtures.*;

public class GeneratePresetTest {
    private final GeneratePreset generator = new GeneratePresetImpl();
    private final List<Unit> types = List.of(type("Knight", 20, 6, 100), type("Archer", 10, 5, 50),
            type("Pikeman", 15, 2, 25), type("Swordsman", 15, 4, 100));

    @Test public void budget() {
        Army army = generator.generate(types, 1500);
        assertEquals(1425, army.getPoints());
        assertEquals(28, army.getUnits().size());
        assertEquals("Archer", army.getUnits().get(0).getUnitType());
    }

    @Test public void limits() {
        Army army = generator.generate(types, 10000);
        Set<String> cells = new HashSet<>(), names = new HashSet<>();
        Map<String, Integer> counts = new HashMap<>();
        int cost = 0;
        for (Unit u : army.getUnits()) {
            int x = u.getxCoordinate(), y = u.getyCoordinate();
            assertTrue(x >= 0 && x <= 2 && y >= 0 && y <= 20);
            assertTrue(cells.add(x + "," + y));
            assertTrue(names.add(u.getName()));
            assertTrue(counts.merge(u.getUnitType(), 1, Integer::sum) <= 11);
            cost += u.getCost();
        }
        assertEquals(44, cells.size());
        assertEquals(cost, army.getPoints());
    }

    @Test public void smallBudgets() {
        assertTrue(generator.generate(types, 0).getUnits().isEmpty());
        assertTrue(generator.generate(types, 24).getUnits().isEmpty());
        assertTrue(generator.generate(List.of(), 100).getUnits().isEmpty());
        assertEquals(1, generator.generate(types, 25).getUnits().size());
    }

    @Test public void tieAndCopies() {
        Unit a = type("A", 10, 1, 5), b = type("B", 21, 2, 10);
        List<Unit> units = generator.generate(List.of(a, b), 20).getUnits();
        Unit first = units.get(0);
        assertEquals("B", first.getUnitType());
        first.setHealth(1);
        first.getAttackBonuses().put("A", 1.0);
        assertEquals(21, units.get(1).getHealth());
        assertEquals(21, b.getHealth());
        assertTrue(b.getAttackBonuses().isEmpty());
        assertTrue(units.get(1).getAttackBonuses().isEmpty());
        assertEquals(0, b.getxCoordinate());
    }

    @Test public void duplicateType() {
        assertEquals(11, generator.generate(List.of(types.get(0), types.get(0)), 3000).getUnits().size());
    }

    @Test public void expensiveTypeDoesNotBlockCheaperOne() {
        Unit costly = type("A", 10, 100, 50);
        Unit free = type("B", 10, 10, 0);
        Unit cheap = type("C", 10, 1, 25);
        Army army = generator.generate(List.of(costly, free, cheap), 25);
        assertEquals(25, army.getPoints());
        assertEquals(1, army.getUnits().size());
        assertEquals("C", army.getUnits().get(0).getUnitType());
    }
}
