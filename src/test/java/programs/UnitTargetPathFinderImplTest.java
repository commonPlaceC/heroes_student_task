package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {

    private UnitTargetPathFinderImpl pathFinder;

    @BeforeEach
    void init() {
        pathFinder = new UnitTargetPathFinderImpl();
    }

    @Test
    @DisplayName("Direct path without obstacles")
    void directPathNoObstacles() {
        var src = makeUnit("Src", 0, 0);
        var dst = makeUnit("Dst", 3, 0);

        var path = pathFinder.getTargetPath(src, dst, Arrays.asList(src, dst));

        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(0, path.getFirst().getX());
        assertEquals(0, path.getFirst().getY());
        assertEquals(3, path.getLast().getX());
        assertEquals(0, path.getLast().getY());
    }

    @Test
    @DisplayName("Diagonal path is optimal")
    void diagonalPathOptimal() {
        var src = makeUnit("Src", 0, 0);
        var dst = makeUnit("Dst", 3, 3);

        var path = pathFinder.getTargetPath(src, dst, Arrays.asList(src, dst));

        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(4, path.size());
        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());
        assertEquals(3, path.get(3).getX());
        assertEquals(3, path.get(3).getY());
    }

    @Test
    @DisplayName("Path avoids obstacles")
    void pathAvoidsObstacles() {
        var src = makeUnit("Src", 0, 0);
        var dst = makeUnit("Dst", 2, 0);
        var block = makeUnit("Block", 1, 0);

        var units = Arrays.asList(src, dst, block);
        var path = pathFinder.getTargetPath(src, dst, units);

        assertNotNull(path);
        assertFalse(path.isEmpty());
        var hitsBlock = path.stream().anyMatch(e -> e.getX() == 1 && e.getY() == 0);
        assertFalse(hitsBlock, "Path should not go through obstacle");
    }

    @Test
    @DisplayName("Blocked target returns empty path")
    void blockedTargetReturnsEmpty() {
        var src = makeUnit("Src", 0, 0);
        var dst = makeUnit("Dst", 2, 2);

        var units = new ArrayList<Unit>();
        units.add(src);
        units.add(dst);
        for (var dx = -1; dx <= 1; dx++) {
            for (var dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    units.add(makeUnit("B", 2 + dx, 2 + dy));
                }
            }
        }

        var path = pathFinder.getTargetPath(src, dst, units);

        assertNotNull(path);
        assertTrue(path.isEmpty());
    }

    @Test
    @DisplayName("Same position returns single point")
    void samePositionSinglePoint() {
        var src = makeUnit("Src", 5, 5);
        var dst = makeUnit("Dst", 5, 5);

        var path = pathFinder.getTargetPath(src, dst, Arrays.asList(src, dst));

        assertNotNull(path);
        assertEquals(1, path.size());
        assertEquals(5, path.getFirst().getX());
        assertEquals(5, path.getFirst().getY());
    }

    @Test
    @DisplayName("Path includes start and end")
    void pathIncludesStartEnd() {
        var src = makeUnit("Src", 1, 1);
        var dst = makeUnit("Dst", 3, 3);

        var path = pathFinder.getTargetPath(src, dst, Arrays.asList(src, dst));

        assertFalse(path.isEmpty());
        assertEquals(1, path.getFirst().getX());
        assertEquals(1, path.getFirst().getY());
        assertEquals(3, path.getLast().getX());
        assertEquals(3, path.getLast().getY());
    }

    @Test
    @DisplayName("Dead units do not block")
    void deadUnitsDoNotBlock() {
        var src = makeUnit("Src", 0, 0);
        var dst = makeUnit("Dst", 2, 0);
        var dead = makeUnit("Dead", 1, 0);
        dead.setAlive(false);

        var path = pathFinder.getTargetPath(src, dst, Arrays.asList(src, dst, dead));

        assertNotNull(path);
        assertEquals(3, path.size());
    }

    @Test
    @DisplayName("Long distance path found")
    void longDistancePathFound() {
        var src = makeUnit("Src", 0, 0);
        var dst = makeUnit("Dst", 20, 15);

        var path = pathFinder.getTargetPath(src, dst, Arrays.asList(src, dst));

        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(20, path.getLast().getX());
        assertEquals(15, path.getLast().getY());
    }

    @Test
    @DisplayName("Path along boundary")
    void pathAlongBoundary() {
        var src = makeUnit("Src", 0, 0);
        var dst = makeUnit("Dst", 0, 10);

        var path = pathFinder.getTargetPath(src, dst, Arrays.asList(src, dst));

        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(11, path.size());
    }

    @Test
    @DisplayName("Empty unit list still finds path")
    void emptyUnitListFindsPath() {
        var src = makeUnit("Src", 5, 5);
        var dst = makeUnit("Dst", 7, 7);

        var path = pathFinder.getTargetPath(src, dst, Collections.emptyList());

        assertNotNull(path);
        assertFalse(path.isEmpty());
    }

    private Unit makeUnit(String name, int x, int y) {
        var u = new Unit(name, "Type", 100, 20, 50, "melee", null, null, x, y);
        u.setAlive(true);
        return u;
    }
}
