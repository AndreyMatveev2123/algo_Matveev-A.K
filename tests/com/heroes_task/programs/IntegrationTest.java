package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static com.heroes_task.programs.Fixtures.*;

import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.util.GameSpeedUtil;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;

public class IntegrationTest {
    @Test public void implementationsComeFromGameJar() {
        for (Class<?> type : List.of(GeneratePresetImpl.class, SimulateBattleImpl.class,
                SuitableForAttackUnitsFinderImpl.class, UnitTargetPathFinderImpl.class)) {
            assertTrue(type.getProtectionDomain().getCodeSource().getLocation().getPath().endsWith("/obf.jar"));
        }
    }

    @Test(timeout = 3000) public void gamePrograms() throws Exception {
        Unit player = at(24, 10);
        Army players = new Army(List.of(player));
        Army computers = new GeneratePresetImpl().generate(List.of(at(0, 0)), 5);
        Unit enemy = computers.getUnits().get(0);
        GameSpeedUtil speed = new GameSpeedUtil(0);
        SuitableForAttackUnitsFinder finder = new SuitableForAttackUnitsFinderImpl();
        UnitTargetPathFinder paths = new UnitTargetPathFinderImpl();
        player.setProgram(new UserKnightProgram(player, players, computers, speed, finder, paths));
        enemy.setProgram(new ComputerKnightProgram(enemy, computers, players, speed, finder, paths));
        List<Unit> targets = new ArrayList<>();
        new SimulateBattleImpl((u, t) -> targets.add(t)).simulate(players, computers);
        assertEquals(List.of(enemy, player, enemy, player, enemy), targets);
        assertFalse(enemy.isAlive());
        assertEquals(2, player.getHealth());
        assertEquals(24, player.getxCoordinate());
    }

    @Test(timeout = 3000) public void knightsAndArchers() throws Exception {
        Unit knight = at(24, 10), enemy = at(2, 10);
        Unit archer = type("Archer", 10, 5, 5), bow = type("Archer", 10, 5, 5);
        archer.setxCoordinate(25);
        bow.setxCoordinate(1);
        archer.setAttackType("Ranged");
        bow.setAttackType("Ranged");
        Army us = new Army(List.of(knight, archer)), them = new Army(List.of(enemy, bow));
        GameSpeedUtil speed = new GameSpeedUtil(0);
        var finder = new SuitableForAttackUnitsFinderImpl();
        var paths = new UnitTargetPathFinderImpl();
        knight.setProgram(new UserKnightProgram(knight, us, them, speed, finder, paths));
        enemy.setProgram(new ComputerKnightProgram(enemy, them, us, speed, finder, paths));
        archer.setProgram(new UserArcherProgram(archer, us, them, speed));
        bow.setProgram(new ComputerArcherProgram(bow, them, us, speed));
        List<Unit> moves = new ArrayList<>();
        new SimulateBattleImpl((u, t) -> moves.add(u)).simulate(us, them);
        assertEquals(archer, moves.get(0));
        assertEquals(bow, moves.get(1));
        assertNotEquals(knight.isAlive() || archer.isAlive(), enemy.isAlive() || bow.isAlive());
    }
}
