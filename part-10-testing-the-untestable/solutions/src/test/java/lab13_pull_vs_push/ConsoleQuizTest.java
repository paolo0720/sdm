package lab13_pull_vs_push;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The console adapter is thin, but with its input and output passed in it is easy to check end to end. */
class ConsoleQuizTest {

    @Test
    void aWholeGameProducesTheExpectedTranscript() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        SquareQuiz quiz = new SquareQuiz(Arrays.stream(new int[]{7, 3, 5}).iterator()::nextInt);

        new ConsoleQuiz(quiz, new Scanner("49\n8\n0\n"), new PrintStream(out, true)).run();

        assertEquals(List.of(
                "What is the square of 7?",
                "Right!",
                "What is the square of 3?",
                "Wrong, it was 9",
                "What is the square of 5?",
                "You scored 1 out of 2"), out.toString().lines().toList());
    }
}
