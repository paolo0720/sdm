package lab11_closed_seam;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The best test you can write for the original version. Would it catch "hour <= 12"? */
class GreeterTest {

    @Test
    void greetsByName() {
        String greeting = new Greeter().greet("Ann");
        assertTrue(greeting.startsWith("Good "));
        assertTrue(greeting.endsWith(", Ann"));
    }
}
