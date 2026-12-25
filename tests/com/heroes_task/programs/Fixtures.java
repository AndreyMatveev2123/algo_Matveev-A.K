package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;

class Fixtures {
    static Unit type(String name, int hp, int attack, int cost) {
        return new Unit(name, name, hp, attack, cost, "Melee", new HashMap<>(), new HashMap<>(), 0, 0);
    }

    static Unit at(int x, int y) {
        Unit u = type("Knight", 10, 4, 5);
        u.setxCoordinate(x);
        u.setyCoordinate(y);
        return u;
    }
}
