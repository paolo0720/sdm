package lab08_system_exit;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A tiny command shell: "add <text>", "save", "quit".
 * Quitting is refused while there are unsaved items.
 * The shell owns the read-eval-print loop: {@link #run} returns when the user is allowed to quit,
 * and only main() decides what "stopping the program" means.
 */
public class TodoShell {

    private record Reply(String text, boolean quit) {
        static Reply say(String text) {
            return new Reply(text, false);
        }
    }

    private final List<String> items = new ArrayList<>();
    private boolean unsaved = false;

    private Reply handle(String command) {
        if (command.startsWith("add ")) {
            items.add(command.substring(4));
            unsaved = true;
            return Reply.say("Added");
        }
        if ("save".equals(command)) {
            unsaved = false;
            return Reply.say("Saved " + items.size() + " items");
        }
        if ("quit".equals(command)) {
            if (unsaved) {
                return Reply.say("You have unsaved items: type save first");
            }
            return new Reply("Bye", true);
        }
        return Reply.say("Unknown command: " + command);
    }

    /** Reads commands until quitting is allowed or the input ends. */
    public void run(InputStream input, PrintStream out) {
        Scanner in = new Scanner(input);
        while (in.hasNextLine()) {
            Reply reply = handle(in.nextLine().trim());
            out.println(reply.text());
            if (reply.quit()) {
                return;
            }
        }
    }

    static void main() {
        new TodoShell().run(System.in, System.out);
        // returning from main ends the program; System.exit(0) would go here, and only here
    }
}
