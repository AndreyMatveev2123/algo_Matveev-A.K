package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static com.heroes_task.programs.Fixtures.*;

public class UnitTargetPathFinderTest {
    private final UnitTargetPathFinder finder = new UnitTargetPathFinderImpl();

    private void check(int steps, Unit a, Unit b, Unit... walls) {
        List<Unit> all = new ArrayList<>(List.of(walls));
        all.add(a);
        all.add(b);
        List<Edge> path = finder.getTargetPath(a, b, all);
        assertEquals(steps + 1, path.size());
        if (path.isEmpty()) return;
        int x = a.getxCoordinate(), y = a.getyCoordinate();
        for (int i = 0; i < path.size(); i++) {
            Edge cell = path.get(i);
            assertEquals(i == 0 ? 0 : 1, Math.max(Math.abs(x - cell.getX()), Math.abs(y - cell.getY())));
            x = cell.getX();
            y = cell.getY();
            assertTrue(x >= 0 && x < 27 && y >= 0 && y < 21);
            for (Unit wall : walls) {
                assertFalse(wall.isAlive() && x == wall.getxCoordinate() && y == wall.getyCoordinate());
            }
        }
        assertEquals(b.getxCoordinate(), x);
        assertEquals(b.getyCoordinate(), y);
    }

    @Test public void axes() {
        check(26, at(0, 20), at(26, 20));
        check(20, at(26, 20), at(26, 0));
    }

    @Test public void diagonal() {
        check(5, at(5, 5), at(0, 0));
        check(1, at(0, 0), at(1, 1), at(1, 0), at(0, 1));
    }

    @Test public void detours() {
        check(2, at(0, 1), at(2, 1), at(1, 1));
        check(4, at(0, 0), at(2, 0), at(1, 0), at(1, 1));
    }

    @Test public void trapped() {
        check(-1, at(0, 0), at(3, 3), at(0, 1), at(1, 0), at(1, 1));
    }

    @Test public void endpoints() {
        check(0, at(1, 1), at(1, 1));
        check(-1, at(-1, 0), at(2, 1));
        check(-1, at(0, 0), at(27, 21));
    }

    @Test public void deadObstacle() {
        Unit dead = at(1, 1);
        dead.setAlive(false);
        check(2, at(0, 0), at(2, 2), dead);
    }
}
