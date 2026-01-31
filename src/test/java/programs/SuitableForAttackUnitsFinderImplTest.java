package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {

    private SuitableForAttackUnitsFinderImpl finder;

    @BeforeEach
    void init() {
        finder = new SuitableForAttackUnitsFinderImpl();
    }

    @Test
    @DisplayName("Left army attack selects minimum Y")
    void leftArmySelectsMinY() {
        var u1 = aliveUnit("U1", 0, 2);
        var u2 = aliveUnit("U2", 0, 0);
        var u3 = aliveUnit("U3", 0, 1);

        var rows = new ArrayList<List<Unit>>();
        rows.add(Arrays.asList(u1, u2, u3));

        var result = finder.getSuitableUnits(rows, true);

        assertEquals(1, result.size());
        assertEquals("U2", result.getFirst().getName());
    }

    @Test
    @DisplayName("Right army attack selects maximum Y")
    void rightArmySelectsMaxY() {
        var u1 = aliveUnit("U1", 0, 24);
        var u2 = aliveUnit("U2", 0, 26);
        var u3 = aliveUnit("U3", 0, 25);

        var rows = new ArrayList<List<Unit>>();
        rows.add(Arrays.asList(u1, u2, u3));

        var result = finder.getSuitableUnits(rows, false);

        assertEquals(1, result.size());
        assertEquals("U2", result.getFirst().getName());
    }

    @Test
    @DisplayName("Multiple rows return one unit each")
    void multipleRowsOneEach() {
        var r0a = aliveUnit("R0A", 0, 1);
        var r0b = aliveUnit("R0B", 0, 0);

        var r1a = aliveUnit("R1A", 1, 2);
        var r1b = aliveUnit("R1B", 1, 0);

        var r2a = aliveUnit("R2A", 2, 1);
        var r2b = aliveUnit("R2B", 2, 0);

        var rows = new ArrayList<List<Unit>>();
        rows.add(Arrays.asList(r0a, r0b));
        rows.add(Arrays.asList(r1a, r1b));
        rows.add(Arrays.asList(r2a, r2b));

        var result = finder.getSuitableUnits(rows, true);

        assertEquals(3, result.size());
        assertTrue(result.contains(r0b));
        assertTrue(result.contains(r1b));
        assertTrue(result.contains(r2b));
    }

    @Test
    @DisplayName("Empty rows are skipped")
    void emptyRowsSkipped() {
        var u = aliveUnit("U", 0, 0);

        var rows = new ArrayList<List<Unit>>();
        rows.add(Collections.emptyList());
        rows.add(Collections.singletonList(u));
        rows.add(null);

        var result = finder.getSuitableUnits(rows, true);

        assertEquals(1, result.size());
        assertEquals("U", result.getFirst().getName());
    }

    @Test
    @DisplayName("Dead units are ignored")
    void deadUnitsIgnored() {
        var dead = deadUnit("Dead", 0, 0);
        var alive = aliveUnit("Alive", 0, 1);

        var rows = new ArrayList<List<Unit>>();
        rows.add(Arrays.asList(dead, alive));

        var result = finder.getSuitableUnits(rows, true);

        assertEquals(1, result.size());
        assertEquals("Alive", result.getFirst().getName());
    }

    @Test
    @DisplayName("All dead in row returns nothing for that row")
    void allDeadRowReturnsNothing() {
        var d1 = deadUnit("D1", 0, 0);
        var d2 = deadUnit("D2", 0, 1);

        var rows = new ArrayList<List<Unit>>();
        rows.add(Arrays.asList(d1, d2));

        var result = finder.getSuitableUnits(rows, true);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Empty input returns empty result")
    void emptyInputReturnsEmpty() {
        var rows = new ArrayList<List<Unit>>();

        var result = finder.getSuitableUnits(rows, true);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Single unit in row is selected")
    void singleUnitSelected() {
        var u = aliveUnit("Solo", 0, 5);

        var rows = new ArrayList<List<Unit>>();
        rows.add(Collections.singletonList(u));

        var result = finder.getSuitableUnits(rows, true);

        assertEquals(1, result.size());
        assertEquals("Solo", result.getFirst().getName());
    }

    private Unit aliveUnit(String name, int x, int y) {
        var u = new Unit(name, "Type", 100, 20, 50, "melee", null, null, x, y);
        u.setAlive(true);
        return u;
    }

    private Unit deadUnit(String name, int x, int y) {
        var u = new Unit(name, "Type", 100, 20, 50, "melee", null, null, x, y);
        u.setAlive(false);
        return u;
    }
}
