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

public class IntegrationTest {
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
}
