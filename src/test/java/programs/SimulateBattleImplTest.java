package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SimulateBattleImplTest {

    private SimulateBattleImpl battle;
    private List<String> log;

    @BeforeEach
    void init() throws Exception {
        battle = new SimulateBattleImpl();
        log = new ArrayList<>();

        PrintBattleLog logger = (attacker, target) -> {
            var entry = attacker.getName() + " -> " + (target != null ? target.getName() : "null");
            log.add(entry);
        };

        var f = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        f.setAccessible(true);
        f.set(battle, logger);
    }

    @Test
    @DisplayName("Battle ends when one army is destroyed")
    void endsWhenArmyDestroyed() throws InterruptedException {
        var p1 = makeUnit("P1", 100, 50, true);
        var c1 = makeUnit("C1", 50, 30, true);

        var pArmy = armyOf(p1);
        var cArmy = armyOf(c1);

        var pProg = mock(Program.class);
        when(pProg.attack()).thenAnswer(_ -> {
            c1.setAlive(false);
            return c1;
        });
        p1.setProgram(pProg);

        var cProg = mock(Program.class);
        when(cProg.attack()).thenReturn(null);
        c1.setProgram(cProg);

        battle.simulate(pArmy, cArmy);

        assertFalse(log.isEmpty());
        assertFalse(c1.isAlive());
    }

    @Test
    @DisplayName("Null target is handled gracefully")
    void nullTargetHandled() throws InterruptedException {
        var p1 = makeUnit("P1", 100, 50, true);
        var c1 = makeUnit("C1", 100, 30, true);

        var pArmy = armyOf(p1);
        var cArmy = armyOf(c1);

        var rounds = new AtomicInteger(0);

        var pProg = mock(Program.class);
        when(pProg.attack()).thenAnswer(_ -> {
            if (rounds.incrementAndGet() >= 2) {
                c1.setAlive(false);
                return c1;
            }
            return null;
        });
        p1.setProgram(pProg);

        var cProg = mock(Program.class);
        when(cProg.attack()).thenReturn(null);
        c1.setProgram(cProg);

        battle.simulate(pArmy, cArmy);

        assertTrue(log.stream().anyMatch(s -> s.contains("-> null")));
    }

    @Test
    @DisplayName("Turn order follows attack power descending")
    void turnOrderByAttack() throws InterruptedException {
        var strong = makeUnit("Strong", 100, 100, true);
        var weak = makeUnit("Weak", 100, 20, true);
        var mid = makeUnit("Mid", 100, 50, true);

        var pArmy = armyOf(weak, strong);
        var cArmy = armyOf(mid);

        var sProg = mock(Program.class);
        when(sProg.attack()).thenAnswer(_ -> {
            mid.setAlive(false);
            return mid;
        });
        strong.setProgram(sProg);

        var wProg = mock(Program.class);
        when(wProg.attack()).thenReturn(null);
        weak.setProgram(wProg);

        var mProg = mock(Program.class);
        when(mProg.attack()).thenReturn(null);
        mid.setProgram(mProg);

        battle.simulate(pArmy, cArmy);

        assertFalse(log.isEmpty());
        assertTrue(log.getFirst().startsWith("Strong"),
                "Strongest unit should act first, got: " + log.getFirst());
    }

    @Test
    @DisplayName("Dead units skip their turn")
    void deadUnitsSkipTurn() throws InterruptedException {
        var p1 = makeUnit("P1", 100, 80, true);
        var c1 = makeUnit("C1", 100, 70, true);
        var c2 = makeUnit("C2", 100, 60, true);

        var pArmy = armyOf(p1);
        var cArmy = armyOf(c1, c2);

        var pAtk = new AtomicInteger(0);

        var p1Prog = mock(Program.class);
        when(p1Prog.attack()).thenAnswer(_ -> {
            var n = pAtk.incrementAndGet();
            if (n == 1) {
                c1.setAlive(false);
                return c1;
            } else {
                c2.setAlive(false);
                return c2;
            }
        });
        p1.setProgram(p1Prog);

        var c1Prog = mock(Program.class);
        when(c1Prog.attack()).thenReturn(p1);
        c1.setProgram(c1Prog);

        var c2Prog = mock(Program.class);
        when(c2Prog.attack()).thenReturn(p1);
        c2.setProgram(c2Prog);

        battle.simulate(pArmy, cArmy);

        var c1Attacks = log.stream().filter(s -> s.startsWith("C1 ->")).count();
        assertEquals(0, c1Attacks, "Dead C1 should not attack. Log: " + log);
    }

    @Test
    @DisplayName("Battle continues for multiple rounds")
    void multipleRounds() throws InterruptedException {
        var p = makeUnit("P", 100, 50, true);
        var c = makeUnit("C", 100, 40, true);

        var pArmy = armyOf(p);
        var cArmy = armyOf(c);

        var counter = new AtomicInteger(0);

        var pProg = mock(Program.class);
        when(pProg.attack()).thenAnswer(_ -> {
            if (counter.incrementAndGet() >= 3) {
                c.setAlive(false);
            }
            return c;
        });
        p.setProgram(pProg);

        var cProg = mock(Program.class);
        when(cProg.attack()).thenReturn(p);
        c.setProgram(cProg);

        battle.simulate(pArmy, cArmy);

        assertTrue(log.size() >= 3, "Should have at least 3 attacks. Log: " + log);
    }

    @Test
    @DisplayName("Empty player army means no battle")
    void emptyPlayerArmyNoBattle() throws InterruptedException {
        var pArmy = armyOf();
        var c1 = makeUnit("C1", 100, 50, true);
        var cArmy = armyOf(c1);

        battle.simulate(pArmy, cArmy);

        assertTrue(log.isEmpty());
    }

    @Test
    @DisplayName("Empty computer army means no battle")
    void emptyComputerArmyNoBattle() throws InterruptedException {
        var p1 = makeUnit("P1", 100, 50, true);
        var pArmy = armyOf(p1);
        var cArmy = armyOf();

        battle.simulate(pArmy, cArmy);

        assertTrue(log.isEmpty());
    }

    @Test
    @DisplayName("All player units dead means no battle")
    void allPlayerDeadNoBattle() throws InterruptedException {
        var dead = makeUnit("Dead", 100, 50, false);
        var pArmy = armyOf(dead);
        var c1 = makeUnit("C1", 100, 50, true);
        var cArmy = armyOf(c1);

        battle.simulate(pArmy, cArmy);

        assertTrue(log.isEmpty());
    }

    @Test
    @DisplayName("Unit killed before its turn skips turn")
    void killedBeforeTurnSkips() throws InterruptedException {
        var p1 = makeUnit("P1", 100, 100, true);
        var c1 = makeUnit("C1", 100, 50, true);
        var c2 = makeUnit("C2", 100, 30, true);

        var pArmy = armyOf(p1);
        var cArmy = armyOf(c1, c2);

        var atkCount = new AtomicInteger(0);

        var p1Prog = mock(Program.class);
        when(p1Prog.attack()).thenAnswer(_ -> {
            var n = atkCount.incrementAndGet();
            if (n == 1) {
                c1.setAlive(false);
                return c1;
            } else {
                c2.setAlive(false);
                return c2;
            }
        });
        p1.setProgram(p1Prog);

        var c1Prog = mock(Program.class);
        when(c1Prog.attack()).thenReturn(p1);
        c1.setProgram(c1Prog);

        var c2Prog = mock(Program.class);
        when(c2Prog.attack()).thenReturn(p1);
        c2.setProgram(c2Prog);

        battle.simulate(pArmy, cArmy);

        var c1Count = log.stream().filter(s -> s.startsWith("C1 ->")).count();
        assertEquals(0, c1Count, "C1 should not attack. Log: " + log);
    }

    @Test
    @DisplayName("Handles large number of units")
    void handlesLargeArmies() throws InterruptedException {
        var pUnits = new ArrayList<Unit>();
        var cUnits = new ArrayList<Unit>();

        for (var i = 0; i < 20; i++) {
            var p = makeUnit("P" + i, 100, 50 + i, true);
            var c = makeUnit("C" + i, 100, 50 + i, true);
            pUnits.add(p);
            cUnits.add(c);
        }

        var pArmy = new Army();
        pArmy.setUnits(pUnits);
        var cArmy = new Army();
        cArmy.setUnits(cUnits);

        var pKill = new AtomicInteger(0);
        var cKill = new AtomicInteger(0);

        for (var p : pUnits) {
            var prog = mock(Program.class);
            when(prog.attack()).thenAnswer(_ -> {
                var idx = pKill.getAndIncrement();
                if (idx < cUnits.size()) {
                    var t = cUnits.get(idx);
                    t.setAlive(false);
                    return t;
                }
                return null;
            });
            p.setProgram(prog);
        }

        for (var c : cUnits) {
            var prog = mock(Program.class);
            when(prog.attack()).thenAnswer(_ -> {
                var idx = cKill.getAndIncrement();
                if (idx < pUnits.size()) {
                    var t = pUnits.get(idx);
                    t.setAlive(false);
                    return t;
                }
                return null;
            });
            c.setProgram(prog);
        }

        var start = System.currentTimeMillis();
        battle.simulate(pArmy, cArmy);
        var elapsed = System.currentTimeMillis() - start;

        assertTrue(elapsed < 5000, "Should complete quickly. Time: " + elapsed + "ms");
        assertFalse(log.isEmpty());
    }

    @Test
    @DisplayName("Equal armies fight until one wins")
    void equalArmiesFight() throws InterruptedException {
        var p1 = makeUnit("P1", 100, 50, true);
        var p2 = makeUnit("P2", 100, 45, true);
        var c1 = makeUnit("C1", 100, 48, true);
        var c2 = makeUnit("C2", 100, 42, true);

        var pArmy = armyOf(p1, p2);
        var cArmy = armyOf(c1, c2);

        var round = new AtomicInteger(0);

        var p1Prog = mock(Program.class);
        when(p1Prog.attack()).thenAnswer(_ -> {
            round.incrementAndGet();
            if (round.get() >= 6) {
                c1.setAlive(false);
                c2.setAlive(false);
            }
            return c1;
        });
        p1.setProgram(p1Prog);

        var p2Prog = mock(Program.class);
        when(p2Prog.attack()).thenReturn(c2);
        p2.setProgram(p2Prog);

        var c1Prog = mock(Program.class);
        when(c1Prog.attack()).thenReturn(p1);
        c1.setProgram(c1Prog);

        var c2Prog = mock(Program.class);
        when(c2Prog.attack()).thenReturn(p2);
        c2.setProgram(c2Prog);

        battle.simulate(pArmy, cArmy);

        assertTrue(log.size() >= 4);
    }

    @Test
    @DisplayName("Logger called after each attack")
    void loggerCalledAfterAttacks() throws InterruptedException {
        var p = makeUnit("P", 100, 60, true);
        var c = makeUnit("C", 100, 50, true);

        var pArmy = armyOf(p);
        var cArmy = armyOf(c);

        var atkCount = new AtomicInteger(0);

        var pProg = mock(Program.class);
        when(pProg.attack()).thenAnswer(_ -> {
            if (atkCount.incrementAndGet() >= 2) {
                c.setAlive(false);
            }
            return c;
        });
        p.setProgram(pProg);

        var cProg = mock(Program.class);
        when(cProg.attack()).thenReturn(p);
        c.setProgram(cProg);

        battle.simulate(pArmy, cArmy);

        assertFalse(log.isEmpty());
    }

    private Army armyOf(Unit... units) {
        var a = new Army();
        a.setUnits(new ArrayList<>(Arrays.asList(units)));
        return a;
    }

    private Unit makeUnit(String name, int hp, int atk, boolean alive) {
        var u = new Unit(name, "Type", hp, atk, 50, "melee", null, null, 0, 0);
        u.setAlive(alive);
        return u;
    }
}
