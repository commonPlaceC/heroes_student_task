package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {

    private GeneratePresetImpl generator;

    @BeforeEach
    void init() {
        generator = new GeneratePresetImpl();
    }

    @Test
    @DisplayName("Total cost stays within budget")
    void totalCostWithinBudget() {
        var templates = buildSampleUnits();
        var budget = 1500;

        var army = generator.generate(templates, budget);

        assertNotNull(army);
        assertNotNull(army.getUnits());
        assertTrue(army.getPoints() <= budget,
                "Total cost " + army.getPoints() + " exceeds budget " + budget);
    }

    @Test
    @DisplayName("Max 11 units per type enforced")
    void maxUnitsPerTypeRespected() {
        var templates = buildSampleUnits();
        var budget = 5000;

        var army = generator.generate(templates, budget);

        var counts = new HashMap<String, Integer>();
        for (var u : army.getUnits()) {
            var t = u.getUnitType();
            counts.put(t, counts.getOrDefault(t, 0) + 1);
        }

        for (var e : counts.entrySet()) {
            assertTrue(e.getValue() <= 11,
                    "Type " + e.getKey() + " has " + e.getValue() + " units, max is 11");
        }
    }

    @Test
    @DisplayName("Higher efficiency units are prioritized")
    void efficiencyPrioritized() {
        var highEff = makeUnit("Good", "Strong", 100, 50, 100);
        var lowEff = makeUnit("Bad", "Weak", 50, 10, 100);

        var templates = Arrays.asList(lowEff, highEff);
        var budget = 200;

        var army = generator.generate(templates, budget);

        var hasStrong = army.getUnits().stream()
                .anyMatch(u -> u.getUnitType().equals("Strong"));
        assertTrue(hasStrong, "Should include higher efficiency units");
    }

    @Test
    @DisplayName("Empty template list produces empty army")
    void emptyTemplatesProduceEmptyArmy() {
        var templates = Collections.<Unit>emptyList();
        var budget = 1500;

        var army = generator.generate(templates, budget);

        assertNotNull(army);
        assertNotNull(army.getUnits());
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    @DisplayName("Zero budget produces empty army")
    void zeroBudgetProducesEmptyArmy() {
        var templates = buildSampleUnits();
        var budget = 0;

        var army = generator.generate(templates, budget);

        assertNotNull(army);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    @DisplayName("Budget is utilized effectively")
    void budgetUtilized() {
        var templates = buildSampleUnits();
        var budget = 1500;

        var army = generator.generate(templates, budget);

        assertTrue(army.getPoints() > 0, "Army should have some units");
    }

    @Test
    @DisplayName("All units have unique names")
    void uniqueNames() {
        var templates = buildSampleUnits();
        var budget = 1500;

        var army = generator.generate(templates, budget);

        var names = new HashSet<String>();
        for (var u : army.getUnits()) {
            assertFalse(names.contains(u.getName()),
                    "Duplicate name found: " + u.getName());
            names.add(u.getName());
        }
    }

    private List<Unit> buildSampleUnits() {
        var list = new ArrayList<Unit>();
        list.add(makeUnit("Archer", "Archer", 50, 15, 30));
        list.add(makeUnit("Knight", "Knight", 100, 25, 60));
        list.add(makeUnit("Pikeman", "Pikeman", 70, 20, 40));
        list.add(makeUnit("Swordsman", "Swordsman", 80, 22, 50));
        return list;
    }

    private Unit makeUnit(String name, String type, int hp, int atk, int cost) {
        return new Unit(name, type, hp, atk, cost, "melee", null, null, 0, 0);
    }
}
