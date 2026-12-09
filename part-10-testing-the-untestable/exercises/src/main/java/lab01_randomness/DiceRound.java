package lab01_randomness;

import java.util.Random;

/**
 * One round of a dice game: roll five six-sided dice.
 * Five equal faces score 50, anything else scores the sum of the faces.
 */
public class DiceRound {
    private final Random random = new Random();

    public int play() {
        int[] dice = new int[5];
        for (int i = 0; i < dice.length; i++) {
            dice[i] = random.nextInt(6);
        }
        return score(dice);
    }

    private int score(int[] dice) {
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
