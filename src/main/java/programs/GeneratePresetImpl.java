package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;
import java.util.stream.Collectors;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int UNIT_LIMIT = 11;
    private static final int COLS = 3;
    private static final int ROWS = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        var sorted = unitList.stream()
                .sorted((u1, u2) -> {
                    var eff1 = (double) u1.getBaseAttack() / u1.getCost();
                    var eff2 = (double) u2.getBaseAttack() / u2.getCost();
                    var cmp = Double.compare(eff2, eff1);
                    if (cmp != 0) return cmp;
                    return Double.compare(
                            (double) u2.getHealth() / u2.getCost(),
                            (double) u1.getHealth() / u1.getCost()
                    );
                })
                .collect(Collectors.toList());

        var units = new ArrayList<Unit>();
        var budget = maxPoints;
        var counters = new HashMap<String, Integer>();
        var pos = 0;

        for (var tpl : sorted) {
            var typeName = tpl.getUnitType();
            var num = counters.getOrDefault(typeName, 0);

            while (num < UNIT_LIMIT && tpl.getCost() <= budget && pos < COLS * ROWS) {
                var c = pos / ROWS;
                var r = pos % ROWS;
                
                units.add(new Unit(
                        typeName + " " + (num + 1),
                        tpl.getUnitType(),
                        tpl.getHealth(),
                        tpl.getBaseAttack(),
                        tpl.getCost(),
                        tpl.getAttackType(),
                        tpl.getAttackBonuses(),
                        tpl.getDefenceBonuses(),
                        c, r
                ));
                
                budget -= tpl.getCost();
                num++;
                pos++;
            }
            counters.put(typeName, num);
        }

        var result = new Army();
        result.setUnits(units);
        result.setPoints(maxPoints - budget);
        return result;
    }
}
