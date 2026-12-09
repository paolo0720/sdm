package lab01_randomness;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiceRoundTest {

    /** A "die" that returns the given faces, in order. */
    private static IntSupplier scripted(int... faces) {
        return Arrays.stream(faces).iterator()::nextInt;
    }

    @Test
    void fiveEqualFacesScoreFifty() {
        assertEquals(50, new DiceRound(scripted(6, 6, 6, 6, 6)).play());
    }

    @Test
    void otherwiseTheScoreIsTheSum() {
        assertEquals(15, new DiceRound(scripted(1, 2, 3, 4, 5)).play());
    }

    @Test
    void fourEqualFacesAreNotEnough() {
        assertEquals(17, new DiceRound(scripted(3, 3, 3, 3, 5)).play());
    }
}
