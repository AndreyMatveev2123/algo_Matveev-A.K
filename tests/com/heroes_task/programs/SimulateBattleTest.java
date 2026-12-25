package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static com.heroes_task.programs.Fixtures.*;

public class SimulateBattleTest {
    private final List<Unit> moves = new ArrayList<>();
    private final List<Unit> targets = new ArrayList<>();
    private final SimulateBattle battle = new SimulateBattleImpl((unit, target) -> {
        moves.add(unit);
        targets.add(target);
    });

    private Unit fighter(int attack, Unit target) {
        Unit u = type("A", 10, attack, 1);
        u.setProgram(new Program(u, null, null, null) {
            @Override public Unit attack() {
                if (target != null) {
                    assertTrue(target.isAlive());
                    target.setHealth(target.getHealth() - unit.getBaseAttack());
                    if (target.getHealth() <= 0) target.setAlive(false);
                }
                return target;
            }
        });
        return u;
    }

    private Army army(Unit... units) {
        return new Army(List.of(units));
    }

    @Test public void empty() throws Exception {
        battle.simulate(army(), army());
        battle.simulate(army(at(0, 0)), army());
        battle.simulate(army(), army(at(25, 2)));
        assertTrue(moves.isEmpty());
    }

    @Test(timeout = 2000) public void stableOrderAndNoTargets() throws Exception {
        Unit a = fighter(2, null), b = fighter(6, null), c = fighter(6, null);
        Unit d = fighter(9, null), e = fighter(10, null);
        battle.simulate(army(a, b, c), army(d, e));
        assertEquals(List.of(b, e, c, d, a, b, e, c, d, a), moves);
        assertEquals(Collections.nCopies(10, null), targets);
    }

    @Test(timeout = 2000) public void attackAfterMissedRound() throws Exception {
        Unit player = at(24, 0), enemy = fighter(1, null);
        player.setProgram(new Program(player, null, null, null) {
            private boolean ready;

            @Override public Unit attack() {
                if (!ready) {
                    ready = true;
                    return null;
                }
                enemy.setAlive(false);
                return enemy;
            }
        });
        battle.simulate(army(player), army(enemy));
        assertEquals(List.of(player, enemy, player), moves);
        assertFalse(enemy.isAlive());
    }

    @Test public void killBeforeTurn() throws Exception {
        Unit dead = fighter(20, null), survivor = fighter(2, null);
        Unit a = fighter(10, dead), b = fighter(10, survivor);
        battle.simulate(army(a, b), army(dead, survivor));
        assertEquals(List.of(a, survivor, b), moves);
        assertSame(dead, targets.get(0));
    }

    @Test public void killAfterTurn() throws Exception {
        Unit a = fighter(1, null), b = fighter(10, a);
        battle.simulate(army(a), army(b, fighter(1, null)));
        assertEquals(List.of(a, b), moves);
    }

    @Test public void severalRounds() throws Exception {
        Unit b = fighter(1, null), a = fighter(4, b);
        battle.simulate(army(a), army(b));
        assertEquals(List.of(a, b, a, b, a), moves);
        assertFalse(b.isAlive());
    }

    @Test public void simultaneous() throws Exception {
        Unit a = at(24, 0), b = at(1, 0);
        a.setProgram(new Program(a, null, null, null) {
            @Override public Unit attack() {
                unit.setAlive(false);
                b.setAlive(false);
                return b;
            }
        });
        battle.simulate(army(a), army(b));
        assertEquals(List.of(a), moves);
    }

    @Test(timeout = 2000) public void fullArmies() throws Exception {
        List<Unit> left = new ArrayList<>(), right = new ArrayList<>();
        for (int i = 0; i < 44; i++) {
            Unit enemy = fighter(1, null);
            left.add(enemy);
            right.add(fighter(1, enemy));
        }
        battle.simulate(new Army(right), new Army(left));
        assertEquals(9 * 88 + 44 + 43, moves.size());
        for (int i = 0; i < 44; i++) {
            int index = 9 * 88 + 2 * i;
            assertSame(right.get(i), moves.get(index));
            if (i < 43) assertSame(left.get(i + 1), moves.get(index + 1));
            assertFalse(left.get(i).isAlive());
        }
    }

    @Test(expected = InterruptedException.class) public void interrupt() throws Exception {
        Unit a = at(24, 0);
        a.setProgram(new Program(a, null, null, null) {
            @Override public Unit attack() throws InterruptedException {
                throw new InterruptedException();
            }
        });
        battle.simulate(army(a), army(at(0, 0)));
    }

    @Test(timeout = 2000) public void movementWithoutDamage() throws Exception {
        Unit player = at(24, 0), enemy = fighter(1, null);
        player.setProgram(new Program(player, null, null, null) {
            @Override public Unit attack() {
                if (unit.getxCoordinate() > 22) {
                    unit.setxCoordinate(unit.getxCoordinate() - 1);
                    return null;
                }
                enemy.setAlive(false);
                return enemy;
            }
        });
        battle.simulate(army(player), army(enemy));
        assertEquals(5, moves.size());
        assertFalse(enemy.isAlive());
    }
}
