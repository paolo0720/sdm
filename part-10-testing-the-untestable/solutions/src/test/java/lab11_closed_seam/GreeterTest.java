package lab11_closed_seam;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GreeterTest {

    @ParameterizedTest
    @CsvSource({
            "00:00, Good morning, Ann",
            "11:59, Good morning, Ann",
            "12:00, Good afternoon, Ann",
            "17:59, Good afternoon, Ann",
            "18:00, Good evening, Ann",
            "23:59, Good evening, Ann"
    })
    void greetingDependsOnTheTimeOfDay(String time, String expectedGreeting, String name) {
        Greeter greeter = new Greeter(() -> LocalTime.parse(time));
        assertEquals(expectedGreeting + ", " + name, greeter.greet(name));
    }
}
