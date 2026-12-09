package lab13_pull_vs_push;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** No console, no window, no thread: each answer is a plain method call. */
class SquareQuizTest {

    /** The numbers the quiz will ask about, in order. */
    private static IntSupplier scripted(int... numbers) {
        return Arrays.stream(numbers).iterator()::nextInt;
    }

    @Test
    void asksForTheSquareOfTheFirstNumber() {
        SquareQuiz quiz = new SquareQuiz(scripted(7, 3));
        assertEquals("What is the square of 7?", quiz.question());
    }

    @Test
    void aRightAnswerIsPraisedAndTheNextQuestionFollows() {
        SquareQuiz quiz = new SquareQuiz(scripted(7, 3));
        assertEquals(new SquareQuiz.Reply("Right!", false), quiz.answer("49"));
        assertEquals("What is the square of 3?", quiz.question());
    }

    @Test
    void aWrongAnswerShowsTheRightSquare() {
        SquareQuiz quiz = new SquareQuiz(scripted(7, 3));
        assertEquals(new SquareQuiz.Reply("Wrong, it was 49", false), quiz.answer("50"));
    }

    @Test
    void somethingThatIsNotANumberKeepsTheSameQuestion() {
        SquareQuiz quiz = new SquareQuiz(scripted(7, 3));
        assertEquals(new SquareQuiz.Reply("Not a number", false), quiz.answer("abc"));
        assertEquals("What is the square of 7?", quiz.question());
    }

    @Test
    void zeroEndsTheGameAndShowsTheScore() {
        SquareQuiz quiz = new SquareQuiz(scripted(7, 3, 5));
        quiz.answer("49");      // right
        quiz.answer("10");      // wrong
        assertEquals(new SquareQuiz.Reply("You scored 1 out of 2", true), quiz.answer("0"));
    }

    /** In the original code 0 can be asked, and then the right answer "0" ends the game. */
    @Test
    void theQuizRefusesToAskForTheSquareOfZero() {
        assertThrows(IllegalStateException.class, () -> new SquareQuiz(scripted(0)));
    }
}
