package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int W = 27;
    private static final int H = 21;
    private static final double STRAIGHT = 1.0;
    private static final double DIAGONAL = 1.41421356237;

    private static final int[] DX = {-1, 1, 0, 0, -1, -1, 1, 1};
    private static final int[] DY = {0, 0, -1, 1, -1, 1, -1, 1};

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        var walls = new boolean[W][H];
        
        existingUnitList.stream()
                .filter(u -> u.isAlive() && u != attackUnit && u != targetUnit)
                .forEach(u -> {
                    var ux = u.getxCoordinate();
                    var uy = u.getyCoordinate();
                    if (ux >= 0 && ux < W && uy >= 0 && uy < H) {
                        walls[ux][uy] = true;
                    }
                });

        var fromX = attackUnit.getxCoordinate();
        var fromY = attackUnit.getyCoordinate();
        var toX = targetUnit.getxCoordinate();
        var toY = targetUnit.getyCoordinate();

        var cost = new double[W][H];
        for (var row : cost) Arrays.fill(row, Double.MAX_VALUE);
        cost[fromX][fromY] = 0;

        var parent = new int[W][H][2];
        for (var plane : parent) for (var row : plane) Arrays.fill(row, -1);

        var heap = new PriorityQueue<double[]>(Comparator.comparingDouble(arr -> arr[0]));
        heap.offer(new double[]{0, fromX, fromY});

        while (!heap.isEmpty()) {
            var node = heap.poll();
            var currCost = node[0];
            var cx = (int) node[1];
            var cy = (int) node[2];

            if (cx == toX && cy == toY) {
                return trace(parent, fromX, fromY, toX, toY);
            }

            if (currCost > cost[cx][cy]) continue;

            for (var i = 0; i < 8; i++) {
                var nx = cx + DX[i];
                var ny = cy + DY[i];

                if (nx < 0 || nx >= W || ny < 0 || ny >= H || walls[nx][ny]) continue;

                var step = (DX[i] != 0 && DY[i] != 0) ? DIAGONAL : STRAIGHT;
                var newCost = cost[cx][cy] + step;

                if (newCost < cost[nx][ny]) {
                    cost[nx][ny] = newCost;
                    parent[nx][ny][0] = cx;
                    parent[nx][ny][1] = cy;
                    heap.offer(new double[]{newCost, nx, ny});
                }
            }
        }

        return List.of();
    }

    private List<Edge> trace(int[][][] parent, int startX, int startY, int endX, int endY) {
        var route = new LinkedList<Edge>();
        var cx = endX;
        var cy = endY;

        while (cx != startX || cy != startY) {
            route.addFirst(new Edge(cx, cy));
            var px = parent[cx][cy][0];
            var py = parent[cx][cy][1];
            if (px < 0) return List.of();
            cx = px;
            cy = py;
        }
        
        route.addFirst(new Edge(startX, startY));
        return route;
    }
}
