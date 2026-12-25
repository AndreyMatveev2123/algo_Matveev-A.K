package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] STEPS = {
        {1, 0}, {-1, 0}, {0, 1}, {0, -1},
        {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    private boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int sx = attackUnit.getxCoordinate(), sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate(), ty = targetUnit.getyCoordinate();
        if (!inside(sx, sy) || !inside(tx, ty)) return List.of();

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            int x = unit.getxCoordinate(), y = unit.getyCoordinate();
            if (unit.isAlive() && inside(x, y)) blocked[x][y] = true;
        }
        blocked[sx][sy] = false;
        blocked[tx][ty] = false;

        boolean[][] seen = new boolean[WIDTH][HEIGHT];
        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(new Edge(sx, sy));
        seen[sx][sy] = true;
        while (!queue.isEmpty()) {
            Edge cell = queue.remove();
            if (cell.getX() == tx && cell.getY() == ty) {
                List<Edge> path = new ArrayList<>();
                while (cell != null) {
                    path.add(cell);
                    cell = previous[cell.getX()][cell.getY()];
                }
                Collections.reverse(path);
                return path;
            }
            for (int[] step : STEPS) {
                int x = cell.getX() + step[0], y = cell.getY() + step[1];
                if (!inside(x, y) || blocked[x][y] || seen[x][y]) continue;
                seen[x][y] = true;
                previous[x][y] = cell;
                queue.add(new Edge(x, y));
            }
        }
        return List.of();
    }
}
