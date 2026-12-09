package lab13_pull_vs_push;

import java.util.Random;
import java.util.Scanner;

/**
 * A tiny quiz: "What is the square of 7?". A wrong or invalid answer is reported;
 * typing 0 ends the game and shows the score.
 */
public class ConsoleQuiz {

    public static void main() {
        Random random = new Random();
        Scanner in = new Scanner(System.in);
        int asked = 0;
        int right = 0;
        int n = random.nextInt(11);
        while (true) {
            System.out.println("What is the square of " + n + "?");
            String line = in.nextLine().trim();
            if ("0".equals(line)) {
                System.out.println("You scored " + right + " out of " + asked);
                return;
            }
            int answer;
            try {
                answer = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Not a number");
                continue;
            }
            asked++;
            if (answer == n * n) {
                right++;
                System.out.println("Right!");
            } else {
                System.out.println("Wrong, it was " + n * n);
            }
            n = random.nextInt(11);
        }
    }
}
