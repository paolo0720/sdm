package lab13_pull_vs_push;

import java.io.PrintStream;
import java.util.Random;
import java.util.Scanner;

/** Console adapter: the only loop left. It reads a line, hands it to the quiz, prints the reply. */
public class ConsoleQuiz {
    private final SquareQuiz quiz;
    private final Scanner in;
    private final PrintStream out;

    public ConsoleQuiz(SquareQuiz quiz, Scanner in, PrintStream out) {
        this.quiz = quiz;
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.println(quiz.question());
            if (!in.hasNextLine()) {
                return;
            }
            SquareQuiz.Reply reply = quiz.answer(in.nextLine());
            out.println(reply.text());
            if (reply.quit()) {
                return;
            }
        }
    }

    static void main() {
        Random random = new Random();
        new ConsoleQuiz(new SquareQuiz(() -> random.nextInt(1, 11)), new Scanner(System.in), System.out).run();
    }
}
