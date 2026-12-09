package lab13_pull_vs_push;

import java.util.function.IntSupplier;

/**
 * The quiz itself, with no loop, no thread, no console and no window. It does not ask for input:
 * whoever has an answer (a console loop, a button) calls answer(), and the quiz replies.
 * The state that used to live in the loop's local variables (current number, score) lives in fields.
 * <pre>
 * production: new SquareQuiz(() -> random.nextInt(1, 11))
 * tests:      new SquareQuiz(scripted(7, 3, 5))
 * </pre>
 */
public class SquareQuiz {

    public record Reply(String text, boolean quit) {
    }

    private final IntSupplier numbers;
    private int current;
    private int asked = 0;
    private int right = 0;

    /** @param numbers the numbers to ask about; 0 is not allowed, because 0 is the quit command */
    public SquareQuiz(IntSupplier numbers) {
        this.numbers = numbers;
        this.current = next();
    }

    public String question() {
        return "What is the square of " + current + "?";
    }

    public Reply answer(String text) {
        String input = text.trim();
        if ("0".equals(input)) {
            return new Reply("You scored " + right + " out of " + asked, true);
        }
        int answer;
        try {
            answer = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return new Reply("Not a number", false);
        }
        asked++;
        int square = current * current;
        current = next();
        if (answer == square) {
            right++;
            return new Reply("Right!", false);
        }
        return new Reply("Wrong, it was " + square, false);
    }

    private int next() {
        int n = numbers.getAsInt();
        if (n == 0) {
            throw new IllegalStateException("The quiz cannot ask for the square of 0: 0 is the quit command");
        }
        return n;
    }
}
