package lab05_console_io;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/** Guess the secret number. Input and output are passed in; the decision is a pure function. */
public class NumberGuessGame {

    public enum Feedback { TOO_LOW, TOO_HIGH, CORRECT }

    private final int secret;
    private final Scanner in;
    private final PrintStream out;

    public NumberGuessGame(int secret, InputStream in, PrintStream out) {
        this.secret = secret;
        this.in = new Scanner(in);
        this.out = out;
    }

    private Feedback evaluate(int guess) {
        if (guess < secret) {
            return Feedback.TOO_LOW;
        }
        if (guess > secret) {
            return Feedback.TOO_HIGH;
        }
        return Feedback.CORRECT;
    }

    /** Plays until the number is found and returns the number of attempts. */
    public int play() {
        int attempts = 0;
        while (true) {
            out.print("Your guess: ");
            if (!in.hasNextLine()) {
                throw new IllegalStateException("Input ended before the number was guessed");
            }
            String line = in.nextLine().trim();
            int guess;
            try {
                guess = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                out.println("Not a number");
                continue;
            }
            attempts++;
            switch (evaluate(guess)) {
                case TOO_LOW -> out.println("Too low");
                case TOO_HIGH -> out.println("Too high");
                case CORRECT -> {
                    out.println("Correct in " + attempts + " attempts");
                    return attempts;
                }
            }
        }
    }

    static void main() {
        new NumberGuessGame(42, System.in, System.out).play();
    }
}
