package lab01_randomness;

import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SixSidedDieTest {

    /** One invariant test of the real random source, with a fixed seed so a failure can be replayed. */
    @Test
    void producesEveryFaceFromOneToSixAndNothingElse() {
        SixSidedDie die = new SixSidedDie(new Random(42));
        Set<Integer> seen = new TreeSet<>();
        for (int i = 0; i < 10_000; i++) {
            seen.add(die.getAsInt());
        }
        assertEquals(Set.of(1, 2, 3, 4, 5, 6), seen);
    }
}
