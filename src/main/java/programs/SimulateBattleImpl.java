package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasLiving(playerArmy) && hasLiving(computerArmy)) {
            var fighters = Stream.concat(
                            getLiving(playerArmy),
                            getLiving(computerArmy)
                    )
                    .sorted(Comparator.comparingInt(Unit::getBaseAttack).reversed())
                    .collect(Collectors.toList());

            for (var fighter : fighters) {
                if (!fighter.isAlive()) continue;
                var victim = fighter.getProgram().attack();
                printBattleLog.printBattleLog(fighter, victim);
            }
        }
    }

    private boolean hasLiving(Army a) {
        return a != null 
                && a.getUnits() != null 
                && a.getUnits().stream().anyMatch(Unit::isAlive);
    }

    private Stream<Unit> getLiving(Army a) {
        if (a == null || a.getUnits() == null) return Stream.empty();
        return a.getUnits().stream().filter(Unit::isAlive);
    }
}
