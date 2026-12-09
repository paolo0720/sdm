package lab08_system_exit;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TodoShellTest {

    /** Runs a fresh shell on the given commands and returns what it printed, line by line. */
    private static List<String> session(String... commands) {
        String input = String.join(System.lineSeparator(), commands);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new TodoShell().run(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        return output.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    void quittingAnEmptyShellIsAllowed() {
        assertEquals(List.of("Bye"), session("quit", "add never read"));
    }

    @Test
    void quittingWithUnsavedItemsIsRefused() {
        assertEquals(List.of("Added", "You have unsaved items: type save first", "Unknown command: dance"),
                session("add buy milk", "quit", "dance"));
    }

    @Test
    void afterSavingQuittingIsAllowed() {
        assertEquals(List.of("Added", "Saved 1 items", "Bye"),
                session("add buy milk", "save", "quit", "add never read"));
    }

    @Test
    void unknownCommandsAreReported() {
        assertEquals(List.of("Unknown command: dance"), session("dance"));
    }
}
