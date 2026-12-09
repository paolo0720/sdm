package lab05_console_io;

import java.util.Scanner;

/**
 * Guess the secret number. Tells you "Too low" / "Too high" until you find it; non-numbers don't count.
 */
public class NumberGuessGame {
    private final int secret;

    public NumberGuessGame(int secret) {
        this.secret = secret;
    }

    public void play() {
        int attempts = 0;
        while (true) {
            System.out.print("Your guess: ");
            Scanner in = new Scanner(System.in);
            String line = in.nextLine().trim();
            int guess;
            try {
                guess = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Not a number");
                continue;
            }
            attempts++;
            if (guess < secret) {
                System.out.println("Too low");
            } else if (guess > secret) {
                System.out.println("Too high");
            } else {
                System.out.println("Correct in " + attempts + " attempts");
                return;
            }
        }
    }

    static void main() {
        new NumberGuessGame(42).play();
    }
}
