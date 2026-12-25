package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {}

    public SimulateBattleImpl(PrintBattleLog log) {
        printBattleLog = log;
    }

    private Queue<Unit> turns(Army army) {
        List<Unit> living = new ArrayList<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) living.add(unit);
        }
        living.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return new ArrayDeque<>(living);
    }

    private long health(Army army) {
        long sum = 0;
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) sum += unit.getHealth();
        }
        return sum;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (true) {
            Queue<Unit> players = turns(playerArmy);
            Queue<Unit> computers = turns(computerArmy);
            int playerCount = players.size(), computerCount = computers.size();
            if (playerCount == 0 || computerCount == 0) return;
            long before = health(playerArmy) + health(computerArmy);
            boolean playerTurn = true;

            while (!players.isEmpty() || !computers.isEmpty()) {
                if (players.isEmpty()) playerTurn = false;
                if (computers.isEmpty()) playerTurn = true;
                Unit unit = playerTurn ? players.remove() : computers.remove();
                if (!unit.isAlive()) continue;
                Unit target = unit.getProgram().attack();
                if (printBattleLog != null) printBattleLog.printBattleLog(unit, target);

                if (!unit.isAlive()) {
                    if (playerTurn) playerCount--;
                    else computerCount--;
                }
                if (target != null && target != unit && !target.isAlive()) {
                    if (playerTurn) computerCount--;
                    else playerCount--;
                }
                if (playerCount == 0 || computerCount == 0) return;
                playerTurn = !playerTurn;
            }
            if (health(playerArmy) + health(computerArmy) >= before) return;
        }
    }
}
