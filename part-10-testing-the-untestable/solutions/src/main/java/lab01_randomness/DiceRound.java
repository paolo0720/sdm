package lab01_randomness;

import java.util.function.IntSupplier;

/**
 * One round of a dice game: roll five six-sided dice.
 * Five equal faces score 50, anything else scores the sum of the faces.
 * The die is passed in, so a test can decide which faces come up.
 */
public class DiceRound {
    private final IntSupplier die;

    public DiceRound(IntSupplier die) {
        this.die = die;
    }

    public int play() {
        int[] dice = new int[5];
        for (int i = 0; i < dice.length; i++) {
            dice[i] = die.getAsInt();
        }
        return score(dice);
    }

    static int score(int[] dice) {
        boolean allEqual = true;
        int sum = 0;
        for (int face : dice) {
            sum += face;
            if (face != dice[0]) {
                allEqual = false;
            }
        }
        return allEqual ? 50 : sum;
    }
}
