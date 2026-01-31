package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        var available = new ArrayList<Unit>();

        for (var row : unitsByRow) {
            if (row == null) continue;
            
            findExposed(row, isLeftArmyTarget).ifPresent(available::add);
        }

        return available;
    }

    private Optional<Unit> findExposed(List<Unit> row, boolean pickMinY) {
        var living = row.stream().filter(Unit::isAlive);
        
        return pickMinY
                ? living.min(Comparator.comparingInt(Unit::getyCoordinate))
                : living.max(Comparator.comparingInt(Unit::getyCoordinate));
    }
}
