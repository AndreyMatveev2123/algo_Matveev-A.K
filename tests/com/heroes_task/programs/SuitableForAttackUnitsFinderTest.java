package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static com.heroes_task.programs.Fixtures.*;

public class SuitableForAttackUnitsFinderTest {
    private final SuitableForAttackUnitsFinder finder = new SuitableForAttackUnitsFinderImpl();

    @Test public void empty() {
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
    }

    @Test public void leftUnsorted() {
        Unit a = at(2, 4), b = at(1, 20);
        assertEquals(List.of(a, b), finder.getSuitableUnits(
                List.of(List.of(a), List.of(at(0, 4)), List.of(b, at(1, 4))), true));
    }

    @Test public void right() {
        Unit a = at(24, 0);
        assertEquals(List.of(a), finder.getSuitableUnits(List.of(List.of(at(26, 0), a)), false));
    }

    @Test public void singleAndDead() {
        Unit a = at(1, 5), b = at(2, 5);
        assertEquals(List.of(a), finder.getSuitableUnits(List.of(List.of(a)), true));
        b.setAlive(false);
        assertEquals(List.of(a), finder.getSuitableUnits(List.of(List.of(a, b)), true));
        assertTrue(finder.getSuitableUnits(List.of(List.of(b)), true).isEmpty());
    }

    @Test public void outsideRows() {
        Unit valid = at(1, 0);
        assertEquals(List.of(valid), finder.getSuitableUnits(
                List.of(List.of(at(0, -1), valid, at(2, 21))), true));
    }
}
