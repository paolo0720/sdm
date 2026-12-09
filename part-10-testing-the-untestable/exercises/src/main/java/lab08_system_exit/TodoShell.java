package lab08_system_exit;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A tiny command shell: "add <text>", "save", "quit".
 * Quitting is refused while there are unsaved items.
 */
public class TodoShell {
    private final List<String> items = new ArrayList<>();
    private boolean unsaved = false;

    public String handle(String command) {
        if (command.startsWith("add ")) {
            items.add(command.substring(4));
            unsaved = true;
            return "Added";
        }
        if ("save".equals(command)) {
            unsaved = false;
            return "Saved " + items.size() + " items";
        }
        if ("quit".equals(command)) {
            if (unsaved) {
                return "You have unsaved items: type save first";
            }
            System.out.println("Bye");
            System.exit(0);
        }
        return "Unknown command: " + command;
    }

    static void main() {
        TodoShell shell = new TodoShell();
        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            System.out.println(shell.handle(in.nextLine().trim()));
        }
    }
}
