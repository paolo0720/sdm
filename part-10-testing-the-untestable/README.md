# Testability lab: thirteen small exercises that are hard to test, and how to fix them

Each exercise is one or two small classes with **no context to learn**. Each one shows a single situation that
makes unit testing hard, and the same situation turned up again and again in past exam projects.

Every exercise has the same four parts:

- **Smell**: the code you start from (`exercises/src/main/java/labNN_<topic>`).
- **Why it hurts**: what goes wrong when you try to test it. Do the "Try it" steps before reading the fix.
- **Fix**: what to change. The hints say *what*, not *how*.
- **Tests**: the tests your refactored code must pass. They fix the shape of the new API, so use them as the spec.
  Copy them into `exercises/src/test/java/labNN_<topic>` once your refactoring compiles.

```
exercises/    the untestable code (+ a few "naive" tests that show the problem)
solutions/   one possible refactoring + the full tests (all green)
```

### The three ideas behind every fix
1. **Pass in what you don't control.** Randomness, time, threads, input/output, the screen, the network, files and
   shared state come in through the constructor, and only `main` creates the real ones.
2. **Separate deciding from doing.** Rules and decisions go in plain objects that return results. Swing, timers,
   threads, sockets and `System.exit` stay in a thin shell that only forwards calls.
3. **Constructors only assign fields.** Don't start threads or timers, open connections or read files in a constructor.

| Lab | Package | Situation | Seam you introduce |
|---|---|---|---|
| 01 | `lab01_randomness` | Randomness | `IntSupplier` die / seeded `RandomGenerator` |
| 02 | `lab02_threads` | A class that starts its own thread | injected `Executor` |
| 03 | `lab03_singleton` | Singleton / global state | pass the object in |
| 04 | `lab04_gui_logic` | Rules inside a GUI event handler | model + controller + `GameView` interface |
| 05 | `lab05_console_io` | `System.in` / `System.out` inside logic | `InputStream` + `PrintStream` parameters, one `Scanner` |
| 06 | `lab06_game_loop` | A timer owns the game logic | `tick()` separated from the timer |
| 07 | `lab07_clock` | Reading the wall clock | `InstantSource` / `Clock` |
| 08 | `lab08_system_exit` | `System.exit` inside logic | return a result, exit only in `main` |
| 09 | `lab09_network` | Network connection in a constructor | `ScoreService` interface + thin socket adapter |
| 10 | `lab10_files` | Files at working-directory paths | `Path` parameter + `@TempDir` |
| 11 | `lab11_closed_seam` | The seam exists but is closed | constructor injection |
| 12 | `lab12_broken_tests` | Tests that are green but broken | fix the *tests* |
| 13 | `lab13_pull_vs_push` | A game loop that asks for input, forced onto a GUI that delivers events | a model with `question()` / `answer()` called by thin adapters |

---

## Lab 01: Randomness (`lab01_randomness`)

### Smell
```java
public class DiceRound {
    private final Random random = new Random();

    /** Roll five dice: five equal faces score 50, otherwise the sum. */
    public int play() {
        int[] dice = new int[5];
        for (int i = 0; i < dice.length; i++) {
            dice[i] = random.nextInt(6);
        }
        return score(dice);
    }
    private int score(int[] dice) { ... }
}
```

### Why it hurts
You cannot choose which faces come up, so the only test you can write is "the score is between 5 and 30, or 50".
That test can't tell a correct game from a broken one.

**Try it:** write a test showing that five sixes score 50. Then look closely at `random.nextInt(6)`: which faces can it
produce? Would any range-based test have caught this?

### Fix
- `DiceRound` should not *create* its randomness: it receives a die as an `IntSupplier` in its constructor.
- Put the real die in its own small class, `SixSidedDie`, which takes a `RandomGenerator` (or `Random`) in its
  constructor. Fix the face range there.
- Production code: `new DiceRound(new SixSidedDie(new Random()))`.

Rule of thumb: inject the *highest-level* decision that keeps the test readable (a die, a coin toss, a deck), not
necessarily the raw `Random`.

### Tests
```java
private static IntSupplier scripted(int... faces) { return Arrays.stream(faces).iterator()::nextInt; }

@Test void fiveEqualFacesScoreFifty()    { assertEquals(50, new DiceRound(scripted(6, 6, 6, 6, 6)).play()); }
@Test void otherwiseTheScoreIsTheSum()   { assertEquals(15, new DiceRound(scripted(1, 2, 3, 4, 5)).play()); }
@Test void fourEqualFacesAreNotEnough()  { assertEquals(17, new DiceRound(scripted(3, 3, 3, 3, 5)).play()); }

/** One invariant test of the real die, with a FIXED seed so any failure can be replayed. */
@Test void producesEveryFaceFromOneToSixAndNothingElse() {
    SixSidedDie die = new SixSidedDie(new Random(42));
    Set<Integer> seen = new TreeSet<>();
    for (int i = 0; i < 10_000; i++) seen.add(die.getAsInt());
    assertEquals(Set.of(1, 2, 3, 4, 5, 6), seen);
}
```

---

## Lab 02: A class that starts its own thread (`lab02_threads`)

### Smell
```java
/** Looks up a word in the background and hands the definition to the callback. Unknown words are an error. */
public class AsyncGlossary {
    private final Map<String, String> definitions = Map.of("cat", "a small furry animal", "dog", "a loyal furry animal");

    public void lookUp(String word, Consumer<String> onFound) {
        new Thread(() -> {
            String definition = definitions.get(word);
            if (definition == null) throw new IllegalArgumentException("Unknown word: " + word);
            onFound.accept(definition);
        }).start();
    }
}
```

### Why it hurts
- `lookUp` returns *before* the answer exists, so every test has to wait for another thread. `Thread.sleep` is slow
  and fragile; waiting on a future with a time limit is the best you can do.
- The `IllegalArgumentException` is thrown on the *other* thread. JUnit never sees it, so the rule "unknown words are an
  error" can't be tested: the test can only time out, and a timeout can't tell "error" from "slow".

**Try it:**
1. Write a test showing that `"cat"` is found. Compare your attempt with the three versions in
   `exercises/src/test/java/lab02_threads/AsyncGlossaryTest.java`. Remove `@Disabled` from `findsCatImmediately` and
   run it several times: what happens, and why?
2. Write a test for `"unicorn"` with `assertThrows`. Why does it fail even though the code does throw?

### Fix
- `AsyncGlossary` must not create the thread itself. It receives an `Executor` in its constructor and calls
  `executor.execute(...)`. The class decides *what* to do; the executor decides *where and when* it runs.
  - Production: `new AsyncGlossary(Executors.newSingleThreadExecutor())`
  - Tests: `new AsyncGlossary(Runnable::run)`: the task runs immediately, on the test thread, so results and exceptions
    reach the test directly.
- If you also want one test on a real background thread, wait for the *result* with a time limit
  (`future.get(2, SECONDS)`) and assert on the test thread. Never sleep.

### Tests
```java
private final AsyncGlossary syncGlossary = new AsyncGlossary(Runnable::run);

@Test void findsTheDefinitionOfAKnownWord() {
    List<String> found = new ArrayList<>();
    syncGlossary.lookUp("cat", found::add);
    assertEquals(List.of("a small furry animal"), found);
}
@Test void anUnknownWordIsAnError() {
    assertThrows(IllegalArgumentException.class, () -> syncGlossary.lookUp("unicorn", definition -> { }));
}
@Test void worksOnARealBackgroundThreadToo() throws Exception {
    AsyncGlossary background = new AsyncGlossary(ForkJoinPool.commonPool());
    CompletableFuture<String> found = new CompletableFuture<>();
    background.lookUp("dog", found::complete);
    assertEquals("a loyal furry animal", found.get(2, SECONDS));   // bounded wait, assertion on the test thread
}
```

---

## Lab 03: Singleton / global state (`lab03_singleton`)

### Smell
```java
public final class Leaderboard {
    private static final Leaderboard INSTANCE = new Leaderboard();
    private final Map<String, Integer> wins = new HashMap<>();
    public static Leaderboard getInstance() { return INSTANCE; }
    public void recordWin(String player) { ... }
    public int winsOf(String player) { ... }
}

public class Match {
    public void finish(String winner) {
        // check that winner played this match, then:
        Leaderboard.getInstance().recordWin(winner);
    }
}
```

### Why it hurts
Every test shares the same leaderboard. Results depend on which tests ran before, so a test passes alone and fails in
the suite. Adding a `reset()` method "for tests" only hides the problem, and it is easy to forget.

**Try it:** open `exercises/src/test/java/lab03_singleton/MatchTest.java`, remove `@Disabled` and run the class. Run each test on
its own, then together. Which one fails? Would it change if JUnit ran them in a different order?

### Fix
- `Leaderboard` becomes an ordinary class with a public constructor: no static instance, no `getInstance()`.
- `Match` receives the `Leaderboard` in its constructor.
- `main` creates *one* leaderboard and passes it around. "Only one" becomes a decision made in `main`, not a rule
  built into the class.

### Tests
```java
@Test void theWinnerGetsOneWin() {
    Leaderboard leaderboard = new Leaderboard();
    new Match("ann", "bob", leaderboard).finish("ann");
    assertEquals(1, leaderboard.winsOf("ann"));
}
@Test void twoMatchesGiveTwoWins() {
    Leaderboard leaderboard = new Leaderboard();
    new Match("ann", "bob", leaderboard).finish("ann");
    new Match("ann", "cid", leaderboard).finish("ann");
    assertEquals(2, leaderboard.winsOf("ann"));
}
@Test void theLoserGetsNoWin() { ... }
@Test void anOutsiderCannotWinAndNothingIsRecorded() {
    Leaderboard leaderboard = new Leaderboard();
    Match match = new Match("ann", "bob", leaderboard);
    assertThrows(IllegalArgumentException.class, () -> match.finish("eve"));
    assertEquals(0, leaderboard.winsOf("eve"));
}
```

---

## Lab 04: Rules inside a GUI event handler (`lab04_gui_logic`)

### Smell
```java
public class TicTacToeFrame extends JFrame {
    private final JButton[][] cells = new JButton[3][3];
    private final JLabel status = new JLabel("X to move");
    private char current = 'X';
    private boolean over = false;

    private void onClick(int r, int c) {                      // called by each button's ActionListener
        if (over) return;
        if (!cells[r][c].getText().isBlank()) { status.setText("Cell taken"); return; }
        cells[r][c].setText(String.valueOf(current));
        if (wins(current)) { status.setText(current + " wins"); over = true; return; }   // reads the button texts!
        if (full())        { status.setText("Draw"); over = true; return; }
        current = current == 'X' ? 'O' : 'X';
        status.setText(current + " to move");
    }
}
```

### Why it hurts
The interesting rules (turn order, occupied cells, win, draw, game over) live in a private method of a `JFrame`, and
the board state *is* the button labels. To test anything you must build a window. A window cannot be created in
headless mode (`HeadlessException`), which is how CI servers usually run, unless they set up a virtual display.
Even then the test is slow and must deal with the Swing event thread.

**Try it:** list the rules in `onClick`. How many could you test today without opening a window?

### Fix
1. **Model** `TicTacToe`: board state, current player, and `Outcome play(int r, int c)`, where
   `enum Outcome { NEXT_TURN, CELL_TAKEN, WIN, DRAW, GAME_OVER }`. No Swing, no user-facing strings.
2. **View interface** `GameView { void showMark(int r, int c, char mark); void showStatus(String text); }`.
3. **Controller** `GameController(TicTacToe game, GameView view)` with `onCellClicked(int r, int c)`. It turns
   outcomes into view calls and has no Swing imports.
4. The `JFrame` implements `GameView` and forwards clicks to the controller. Nothing is left in it worth unit-testing
   (this is the *humble object* pattern).

### Tests
```java
// Model
@Test void xStartsAndPlayersAlternate() {
    TicTacToe game = new TicTacToe();
    assertEquals('X', game.currentPlayer());
    assertEquals(NEXT_TURN, game.play(0, 0));
    assertEquals('O', game.currentPlayer());
}
@Test void anOccupiedCellIsRefusedAndTheTurnDoesNotChange() { ... CELL_TAKEN ... }
@Test void threeInARowWins()                 { assertEquals(WIN, playAll(new TicTacToe(), 0,0, 1,0, 0,1, 1,1, 0,2)); }
@Test void aFullBoardWithoutLinesIsADraw()   { assertEquals(DRAW, playAll(new TicTacToe(), 0,0, 0,1, 0,2, 1,1, 1,0, 1,2, 2,1, 2,0, 2,2)); }
@Test void noMovesAfterTheGameIsOver()       { ... GAME_OVER ... }

// Controller, with a fake view that records what it was asked to show
private static class RecordingView implements GameView {
    final List<String> shown = new ArrayList<>();
    public void showMark(int r, int c, char mark) { shown.add(mark + "@" + r + "," + c); }
    public void showStatus(String text)           { shown.add(text); }
}
@Test void aClickShowsTheMarkAndWhoIsNext() {
    controller.onCellClicked(1, 1);
    assertEquals(List.of("X@1,1", "O to move"), view.shown);
}
@Test void clickingAnOccupiedCellShowsAnError() { ... "Cell taken" ... }
@Test void theWinnerIsAnnouncedAndFurtherClicksAreIgnored() { ... "X wins", then no more updates ... }
```
The full versions are in `solutions/src/test/java/lab04_gui_logic`.

---

## Lab 05: `System.in` / `System.out` inside logic (`lab05_console_io`)

### Smell
```java
public class NumberGuessGame {
    public NumberGuessGame(int secret) { ... }

    public void play() {
        int attempts = 0;
        while (true) {
            System.out.print("Your guess: ");
            Scanner in = new Scanner(System.in);              // a new Scanner at every prompt
            String line = in.nextLine().trim();
            // parse; "Not a number" doesn't count as an attempt
            // compare with secret: "Too low" / "Too high" / "Correct in N attempts"
        }
    }
}
```

### Why it hurts
To test it you must replace the *global* `System.in`/`System.out` (and remember to restore them). The result comes
back only as printed text, and the decision ("too low?") is buried in the I/O loop.

**Try it:** in a test, call `System.setIn(new ByteArrayInputStream("50\n80\n70\n".getBytes()))` and run
`new NumberGuessGame(70).play()`. It crashes with `NoSuchElementException` after the first guess. Why? (Hint: how much
does a `Scanner` read from its stream at a time?) The program "works" when typed by hand, so this is a real bug that
only a test reveals.

### Fix
- Constructor: `NumberGuessGame(int secret, InputStream in, PrintStream out)`. Wrap `in` in *one* `Scanner`, created
  in the constructor and kept in a field.
- Separate the decision from the printing: `Feedback evaluate(int guess)`, where
  `enum Feedback { TOO_LOW, TOO_HIGH, CORRECT }`; `play()` only turns the feedback into text.
- `play()` returns the number of attempts.
- If input ends early, fail with a clear `IllegalStateException`.
- `main`: `new NumberGuessGame(42, System.in, System.out).play()`.

### Tests
```java
@Test void aWholeGameProducesTheExpectedTranscript() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    NumberGuessGame game = new NumberGuessGame(70, new ByteArrayInputStream("abc\n50\n80\n70\n".getBytes()),
            new PrintStream(out, true));
    assertEquals(3, game.play());
    assertEquals(List.of(
            "Your guess: Not a number",
            "Your guess: Too low",
            "Your guess: Too high",
            "Your guess: Correct in 3 attempts"), out.toString().lines().toList());
}
@Test void runningOutOfInputIsReportedClearly() {
    NumberGuessGame game = new NumberGuessGame(70, new ByteArrayInputStream("50\n".getBytes()),
            new PrintStream(new ByteArrayOutputStream()));
    assertThrows(IllegalStateException.class, game::play);
}
```
The full versions are in `solutions/src/test/java/lab05_console_io`.

---

## Lab 06: A timer owns the game logic (`lab06_game_loop`)

### Smell
```java
public class BouncingBallPanel extends JPanel {
    private int x = 50, y = 50, vx = 3, vy = 2, bounces = 0;

    public BouncingBallPanel() {
        new Timer(16, e -> {                                  // started in the constructor
            x += vx; y += vy;
            if (x < 0 || x > getWidth() - SIZE)  { vx = -vx; bounces++; }
            if (y < 0 || y > getHeight() - SIZE) { vy = -vy; bounces++; }
            repaint();
        }).start();
    }
}
```

### Why it hurts
You can't advance the simulation by exactly one step. Building the panel in a test starts a real timer that keeps
changing the state *while* the test reads it, which is a race inside your own test. The physics is only reachable
through Swing.

**Try it:** can the ball be drawn partly outside the box? Follow `x` for a ball at `x = 379` moving right at 3 px per
tick. How would you write a test that checks "the ball never leaves the box"?

### Fix
- Move the state and the step into a plain class `Ball(maxX, maxY, x, y, vx, vy)` with `tick()`, `x()`, `y()` and
  `bounces()`. While you're there, fix the bounce so the ball is reflected *back inside* the box.
- The panel receives a `BouncingBall`. Its timer only calls `ball.tick(); repaint();`, and it starts in a separate
  `start()` method, not in the constructor.
- The box follows the window: add `resizeBox(maxX, maxY)` to the ball and call it from the panel's
  `componentResized` listener. If the box shrinks, the ball is moved back inside.
- Extension: make it `update(double dtSeconds)` and let the caller pass the elapsed time (see Lab 07).

### Tests
```java
@Test void eachTickMovesTheBallByItsVelocity() {
    Ball ball = new Ball(100, 100, 10, 20, 3, 2);
    ball.tick();
    assertEquals(13, ball.x()); assertEquals(22, ball.y()); assertEquals(0, ball.bounces());
}
@Test void hittingTheRightWallReflectsTheBall() {
    Ball ball = new Ball(10, 100, 9, 50, 3, 0);
    ball.tick();                                   // would reach 12: reflected to 8
    assertEquals(8, ball.x()); assertEquals(1, ball.bounces());
    ball.tick();
    assertEquals(5, ball.x());                     // now moving left
}
@Test void hittingTheTopWallReflectsTheBall() { ... }
@Test void theBallNeverLeavesTheBox() {
    Ball ball = new Ball(380, 280, 50, 50, 3, 2);
    for (int i = 0; i < 10_000; i++) {
        ball.tick();
        assertTrue(ball.x() >= 0 && ball.x() <= 380, "x out of the box: " + ball.x());
        assertTrue(ball.y() >= 0 && ball.y() <= 280, "y out of the box: " + ball.y());
    }
}
```

---

## Lab 07: Reading the wall clock (`lab07_clock`)

### Smell
```java
public class Cannon {                                   // at most one shot every 300 ms
    private static final long COOLDOWN_MS = 300;
    private long lastShot = 0;

    public boolean fire() {
        long now = System.currentTimeMillis();
        if (now - lastShot < COOLDOWN_MS) return false;
        lastShot = now; shotsFired++; return true;
    }
}
```

### Why it hurts
The only way to let time pass in a test is `Thread.sleep`. Tests become slow and timing-dependent, and boundaries
cannot be tested at all: "299 ms is too early, 300 ms is fine" is impossible to check with `sleep`.

**Try it:** run `exercises/src/test/java/lab07_clock/CannonTest.java`. How long does it take? What happens on a slow CI machine
if the computer pauses for 300 ms between the first and second `fire()`?

### Fix
- `Cannon(InstantSource clock)`. `InstantSource` is a one-method interface (`Instant instant()`, Java 17+);
  `java.time.Clock` implements it.
- Use `Instant`/`Duration` instead of raw `long` milliseconds.
- Production: `new Cannon(InstantSource.system())`.
- In tests, use a small fake clock that only moves when the test says so.

### Tests
```java
private static class FakeClock implements InstantSource {
    private Instant now = Instant.parse("2026-01-01T10:00:00Z");
    public Instant instant() { return now; }
    void advance(Duration d) { now = now.plus(d); }
}
private final FakeClock clock = new FakeClock();
private final Cannon cannon = new Cannon(clock);

@Test void theFirstShotIsAlwaysAllowed() { assertTrue(cannon.fire()); }
@Test void a299msGapIsTooShort() { cannon.fire(); clock.advance(Duration.ofMillis(299)); assertFalse(cannon.fire()); }
@Test void exactly300msIsEnough() { cannon.fire(); clock.advance(Duration.ofMillis(300)); assertTrue(cannon.fire()); }
@Test void aRefusedShotDoesNotRestartTheCooldown() {
    cannon.fire();
    clock.advance(Duration.ofMillis(200)); assertFalse(cannon.fire());
    clock.advance(Duration.ofMillis(100)); assertTrue(cannon.fire());
    assertEquals(2, cannon.shotsFired());
}
```
These four tests run in about a millisecond, and they always give the same result.

---

## Lab 08: `System.exit` inside logic (`lab08_system_exit`)

### Smell
```java
public class TodoShell {                       // "add <text>", "save", "quit"; quit is refused with unsaved items
    public String handle(String command) {
        ...
        if (command.equals("quit")) {
            if (unsaved) return "You have unsaved items: type save first";
            System.out.println("Bye");
            System.exit(0);
        }
        return "Unknown command: " + command;
    }
}
```

### Why it hurts
The most important rule, "you may quit only when everything is saved", is the one branch you cannot test. Reaching
it kills the JVM that runs the tests: Gradle reports a crashed test worker instead of a failed assertion.

**Try it:** write a test showing that `quit` is *allowed* after `save`. What happens?

### Fix
- The private `handle` *returns a decision* instead of acting on it: `record Reply(String text, boolean quit)`.
- The shell owns its read-eval-print loop, `run(InputStream, PrintStream)`, which *returns* once quitting is
  allowed (the same seam as lab 05). `run` is the only public method, and the tests use it too.
- `main` is one line, `new TodoShell().run(System.in, System.out)`. The program ends when `main` returns; if you
  need an exit code, call `System.exit` in `main` and nowhere else.
- Other options: an `enum Outcome { CONTINUE, QUIT }`, or a dedicated exception that `main` catches.

### Tests
A trailing command in the input shows whether the shell stopped reading: if it did not quit, that command gets an answer.
```java
private static List<String> session(String... commands) {
    String input = String.join(System.lineSeparator(), commands);
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    new TodoShell().run(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
            new PrintStream(output, true, StandardCharsets.UTF_8));
    return output.toString(StandardCharsets.UTF_8).lines().toList();
}
@Test void quittingAnEmptyShellIsAllowed() {
    assertEquals(List.of("Bye"), session("quit", "add never read"));
}
@Test void quittingWithUnsavedItemsIsRefused() {
    assertEquals(List.of("Added", "You have unsaved items: type save first", "Unknown command: dance"),
            session("add buy milk", "quit", "dance"));
}
@Test void afterSavingQuittingIsAllowed() {
    assertEquals(List.of("Added", "Saved 1 items", "Bye"),
            session("add buy milk", "save", "quit", "add never read"));
}
@Test void unknownCommandsAreReported() {
    assertEquals(List.of("Unknown command: dance"), session("dance"));
}
```

---

## Lab 09: Network connection in a constructor (`lab09_network`)

### Smell
```java
public class HighScoreClient {
    public HighScoreClient() {                              // connects as soon as it is created
        Socket socket = new Socket("scores.example.invalid", 4444);  ...
    }
    public boolean submit(String player, int score) throws IOException {
        out.println("SUBMIT " + player + " " + score);      // server answers "OK" or "REJECTED"
        return "OK".equals(in.readLine());
    }
}

public class GameOverHandler {
    private final HighScoreClient client = new HighScoreClient();
    public String onGameOver(String player, int score) {
        if (score <= 0) return "No score to submit";
        try { return client.submit(player, score) ? "Score submitted!" : "Score rejected by the server"; }
        catch (IOException e) { return "Server unreachable, score not saved"; }
    }
}
```

### Why it hurts
`new GameOverHandler()` fails in a test (`UnknownHostException`) before you can call anything. With a real server it
would be slow, would need the network, and you couldn't make it reject a score or go down on purpose. Four simple rules
(accepted, rejected, unreachable, zero score) can't be tested.

**Try it:** write a test for "a zero score is never sent". Why can't it even get to the assertion?

### Fix
1. Describe what the game *needs*, in the game's own words: `interface ScoreService { boolean submit(String player, int score) throws IOException; }`.
2. `GameOverHandler(ScoreService scores)`. Unit tests pass a lambda as the service.
3. Move the protocol into a thin adapter, `SocketScoreService(String host, int port, Duration timeout)`. It does nothing
   in its constructor, opens one connection per call, and sets timeouts.
4. Test the adapter with a few *integration* tests against a stub server on `localhost`, port `0` (the operating system
   picks a free port). Never use a real external host.

### Tests
```java
// Unit tests: the network replaced by one-line fakes
@Test void anAcceptedScoreIsReported() { assertEquals("Score submitted!", new GameOverHandler((p, s) -> true).onGameOver("ann", 42)); }
@Test void aRejectedScoreIsReported()  { assertEquals("Score rejected by the server", new GameOverHandler((p, s) -> false).onGameOver("ann", 42)); }
@Test void anUnreachableServerIsReported() {
    GameOverHandler handler = new GameOverHandler((p, s) -> { throw new IOException("connection refused"); });
    assertEquals("Server unreachable, score not saved", handler.onGameOver("ann", 42));
}
@Test void aZeroScoreIsNeverSent() {
    GameOverHandler handler = new GameOverHandler((p, s) -> fail("the server must not be contacted"));
    assertEquals("No score to submit", handler.onGameOver("ann", 0));
}

// Integration tests for the adapter: local stub server, ephemeral port, bounded waits
@Test void sendsTheProtocolLineAndUnderstandsOk() throws Exception {
    try (ServerSocket server = new ServerSocket(0)) {
        server.setSoTimeout(2000);
        CompletableFuture<String> received = CompletableFuture.supplyAsync(() -> {
            /* accept one client, read one line, answer "OK", return the line read */
        });
        ScoreService service = new SocketScoreService("localhost", server.getLocalPort(), Duration.ofSeconds(2));
        assertTrue(service.submit("ann", 42));
        assertEquals("SUBMIT ann 42", received.get(2, SECONDS));
    }
}
@Test void anUnreachableServerIsAnIOException() { ... }
```
The full stub server is in `solutions/src/test/java/lab09_network/SocketScoreServiceTest.java`.

---

## Lab 10: Files at working-directory paths (`lab10_files`)

### Smell
```java
public class HighScores {
    private final Path file = Path.of("highscores.txt");           // relative to... where?
    public void add(String player, int score) throws IOException { /* append "player;score" */ }
    public List<String> top(int n) throws IOException { /* best n, "player score", highest first */ }
}
```

### Why it hurts
The file ends up wherever the program happens to be started: the project folder under Gradle, somewhere else in the
IDE. Tests leave the file behind, so the *second* run sees the first run's scores. Two tests using the file
interfere with each other.

**Try it:** remove `@Disabled` from `exercises/src/test/java/lab10_files/HighScoresTest.java` and run it twice. Then look in
`exercises/`.

### Fix
- `HighScores(Path file)`. The caller decides where the file lives, for example under the user's home folder.
- In tests, use JUnit's `@TempDir`: a fresh, empty folder for each test, deleted automatically afterwards.
- For *read-only* data shipped with the program, use `getClass().getResourceAsStream(...)` instead of a path.

### Tests
```java
@TempDir Path dir;

@Test void noFileMeansNoScores() throws Exception { assertEquals(List.of(), new HighScores(dir.resolve("scores.txt")).top(3)); }
@Test void bestScoresComeFirst() throws Exception {
    HighScores scores = new HighScores(dir.resolve("scores.txt"));
    scores.add("ann", 10); scores.add("bob", 30);
    assertEquals(List.of("bob 30", "ann 10"), scores.top(2));
}
@Test void onlyTheRequestedNumberIsReturned() throws Exception { ... }
@Test void scoresSurviveARestart() throws Exception {
    Path file = dir.resolve("scores.txt");
    new HighScores(file).add("ann", 10);
    assertEquals(List.of("ann 10"), new HighScores(file).top(5));
}
```

---

## Lab 11: The seam exists but is closed (`lab11_closed_seam`)

### Smell
```java
public interface TimeSource { LocalTime now(); }                   // a good abstraction...
public class SystemTimeSource implements TimeSource { ... }

public class Greeter {                                             // morning < 12:00 <= afternoon < 18:00 <= evening
    private final TimeSource time = new SystemTimeSource();        // ...that nobody can replace
    public String greet(String name) { ... }
}
```

### Why it hurts
Someone did the hard part (an interface) and then wired the real implementation in with `new`, so the interface
achieves nothing. The test in `exercises/src/test/java/lab11_closed_seam/GreeterTest.java` is the best you can do: it checks the
greeting *format*, never which greeting, and its result depends on when you run it.

**Try it:** change `hour < 12` to `hour <= 12`. Does the existing test notice? When would it notice?

### Fix
- Add a constructor `Greeter(TimeSource time)` and make it the only one. Resist adding a no-argument "convenience"
  constructor that does `this(new SystemTimeSource())`: it re-closes the seam by default, and `Greeter` again depends
  on the concrete class. Production code wires the real thing where the application is assembled:
  `new Greeter(new SystemTimeSource())` in `main`.
- In general: a seam only helps if `main` (or the test) actually plugs something into it. Look for `new` of a
  collaborator inside a class that already has an interface.

### Tests
```java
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
```

---

## Lab 12: Tests that are green but broken (`lab12_broken_tests`)

This time the production code (`ScoreNotifier`, which runs listeners on an injected `Executor`) is fine. The exercise
is the **test class**.

### Smell
`exercises/src/test/java/lab12_broken_tests/ScoreNotifierTest.java`:
```java
@Test void listenersReceiveTheScore() {
    ScoreNotifier notifier = new ScoreNotifier(Executors.newSingleThreadExecutor());
    notifier.addListener(score -> assertEquals(99, score));        // we publish 10 ... and the test is green
    notifier.publish(10);
}

@Test void allListenersAreCalled() throws InterruptedException {
    ScoreNotifier notifier = new ScoreNotifier(Executors.newCachedThreadPool());
    List<Integer> received = new ArrayList<>();
    notifier.addListener(received::add); notifier.addListener(received::add);
    notifier.publish(5);
    Thread.sleep(200);
    assertEquals(2, received.size());
}

@Test void theScoreIsPrinted() {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    System.setOut(new PrintStream(buffer));
    new ConsoleScoreListener().accept(7);
    assertTrue(buffer.toString().contains("7"));
}

@Disabled("fails sometimes on CI")
@Test void scoresArriveInPublishingOrder() { ... cached thread pool ... Thread.sleep(100) ... }
```

### Why it hurts
Every one of these tests gives false confidence:
- **Assertion on another thread.** The `AssertionError` is thrown inside the executor thread, JUnit never sees it, and
  the test can never fail.
- **`sleep` as synchronisation.** It is slow, it fails under load, and `ArrayList` isn't safe for two threads to add
  to at once.
- **Global stream replaced and never restored.** Every later test now prints into this buffer. `contains("7")` would
  also accept `"Error 17"`.
- **`@Disabled` because "flaky".** The flakiness is real: a thread pool does not promise any order. Disabling the test
  hides the question instead of answering it.

**Try it:** for each test, write down in one sentence why it can pass while the code is wrong.

### Fix
- `ScoreNotifier` already has the right seam, so use it: `new ScoreNotifier(Runnable::run)`. Listeners then run on the
  test thread, deterministically and in order.
- Give `ConsoleScoreListener` a `PrintStream` in its constructor (Lab 05) and assert the *exact* line.
- Re-enable the ordering test. With a direct executor the order is defined, and with a thread pool it isn't, which is a
  design decision worth writing down.

### Tests
```java
private final ScoreNotifier notifier = new ScoreNotifier(Runnable::run);

@Test void listenersReceiveTheScore() {
    List<Integer> received = new ArrayList<>();
    notifier.addListener(received::add);
    notifier.publish(10);
    assertEquals(List.of(10), received);
}
@Test void allListenersAreCalled() {
    List<String> calls = new ArrayList<>();
    notifier.addListener(score -> calls.add("first " + score));
    notifier.addListener(score -> calls.add("second " + score));
    notifier.publish(5);
    assertEquals(List.of("first 5", "second 5"), calls);
}
@Test void scoresArriveInPublishingOrder() { ... assertEquals(List.of(1, 2), received); }
@Test void theScoreIsPrinted() {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    new ConsoleScoreListener(new PrintStream(buffer, true)).accept(7);
    assertEquals(List.of("New score: 7"), buffer.toString().lines().toList());
}
```

---

## Lab 13: A loop that asks for input, forced onto a GUI (`lab13_pull_vs_push`)

This is the most frequent cause of threads in past exam projects. A game written as a console loop
("ask, read the answer, check it, repeat") gets a Swing interface. A window cannot "read the next line":
the answer arrives when the user clicks. To keep the loop, it is moved to its own thread and the click
hands the answer over with `wait`/`notify`, a busy-wait, or a semaphore. The thread was never needed.

### Smell
```java
public class ConsoleQuiz {                       // "What is the square of 7?"; typing 0 ends the game
    public static void main(String[] args) {
        Random random = new Random();
        Scanner in = new Scanner(System.in);
        int asked = 0, right = 0;
        int n = random.nextInt(11);
        while (true) {
            System.out.println("What is the square of " + n + "?");
            String line = in.nextLine().trim();
            if (line.equals("0")) { System.out.println("You scored " + right + " out of " + asked); return; }
            // parse ("Not a number" keeps the question), count, "Right!" / "Wrong, it was 49", next n
        }
    }
}

public class SwingQuiz extends JFrame {          // the same quiz, with a window
    private String pendingAnswer;

    public SwingQuiz() {
        // question label, answer field, "Answer" button, status label
        answerButton.addActionListener(e -> post(answerField.getText()));
        new Thread(this::gameLoop).start();      // the loop of ConsoleQuiz, copied, on its own thread
    }
    private synchronized void post(String text) { pendingAnswer = text; notify(); }
    private synchronized String waitForAnswer() throws InterruptedException {
        if (pendingAnswer == null) wait();
        String text = pendingAnswer; pendingAnswer = null; return text;
    }
    private void gameLoop() { /* the same loop, with waitForAnswer() instead of in.nextLine()
                                 and question.setText(...) instead of System.out.println(...) */ }
}
```

### Why it hurts
- **Duplication:** the rules (score, parsing, "0 ends the game") exist twice. Fix a bug in one copy and the other
  keeps it.
- **A thread that should not exist:** `SwingQuiz` needs a game thread, a hand-made mailbox with `wait`/`notify`
  (`if` instead of `while`: a spurious wake-up breaks it), and it changes Swing labels from the game thread instead
  of the Swing event thread.
- **Nothing is testable:** `Random`, `System.in`/`System.out` and the window are created inside, and the rules
  only run inside an endless loop or behind a button.
- **A hidden bug:** read the rules carefully. What happens when the quiz asks for the square of `0`?

**Try it:**
1. Try to write a test for "a right answer is praised" against `ConsoleQuiz`, and then against `SwingQuiz`.
   What would you need to control? What can you not control?
2. Find the bug about `0` by reading the code. Which test would have shown it?

### Fix
*Invert the control*: the quiz must not **ask** for input; whoever has an answer **gives** it to the quiz.
- Create one class with the rules and no I/O: `SquareQuiz` with `String question()` and
  `Reply answer(String text)`, where `record Reply(String text, boolean quit)` (the same shape as in Lab 08).
- What lived in the loop's local variables (current number, how many asked, how many right) becomes fields:
  between two answers, the quiz simply waits in its state.
- The random numbers are passed in, as in Lab 01: `SquareQuiz(IntSupplier numbers)`.
- Fix the `0` bug: the quiz refuses to ask for the square of `0` (it is the quit command), and production draws
  numbers from 1 to 10: `new SquareQuiz(() -> random.nextInt(1, 11))`.
- Two thin adapters remain:
  - `ConsoleQuiz(SquareQuiz quiz, Scanner in, PrintStream out)`: the only loop left. Print `question()`, read a line,
    print `answer(line).text()`, stop on quit.
  - `SwingQuiz(SquareQuiz quiz)`: the button listener calls `quiz.answer(...)` and shows the reply and the next
    question. No loop, no thread, no mailbox: everything happens on the Swing event thread.

### Tests
```java
private static IntSupplier scripted(int... numbers) { return Arrays.stream(numbers).iterator()::nextInt; }

@Test void asksForTheSquareOfTheFirstNumber() {
    assertEquals("What is the square of 7?", new SquareQuiz(scripted(7, 3)).question());
}
@Test void aRightAnswerIsPraisedAndTheNextQuestionFollows() {
    SquareQuiz quiz = new SquareQuiz(scripted(7, 3));
    assertEquals(new SquareQuiz.Reply("Right!", false), quiz.answer("49"));
    assertEquals("What is the square of 3?", quiz.question());
}
@Test void aWrongAnswerShowsTheRightSquare() { ... "Wrong, it was 49" ... }
@Test void somethingThatIsNotANumberKeepsTheSameQuestion() { ... "Not a number", still "What is the square of 7?" ... }
@Test void zeroEndsTheGameAndShowsTheScore() {
    SquareQuiz quiz = new SquareQuiz(scripted(7, 3, 5));
    quiz.answer("49");      // right
    quiz.answer("10");      // wrong
    assertEquals(new SquareQuiz.Reply("You scored 1 out of 2", true), quiz.answer("0"));
}
@Test void theQuizRefusesToAskForTheSquareOfZero() {
    assertThrows(IllegalStateException.class, () -> new SquareQuiz(scripted(0)));
}

// The console adapter, end to end (Lab 05 style)
@Test void aWholeGameProducesTheExpectedTranscript() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    SquareQuiz quiz = new SquareQuiz(Arrays.stream(new int[]{7, 3, 5}).iterator()::nextInt);
    new ConsoleQuiz(quiz, new Scanner("49\n8\n0\n"), new PrintStream(out, true)).run();
    assertEquals(List.of(
            "What is the square of 7?", "Right!",
            "What is the square of 3?", "Wrong, it was 9",
            "What is the square of 5?", "You scored 1 out of 2"), out.toString().lines().toList());
}
```
The Swing adapter has no test: it only forwards clicks and shows replies, so there is nothing left to get wrong.

---

## Checklist to keep after the lab

When a test needs any of the following, look for the missing constructor parameter instead:

| If your test needs… | …the code is missing |
|---|---|
| "any of", "between … and …", many repetitions | an injected random source or decision (Lab 01) |
| `Thread.sleep`, polling loops | an injected executor or clock, or a future/latch to wait on (Labs 02, 07) |
| a `reset()` method, a specific test order | an object passed in instead of a global (Lab 03) |
| a `JFrame`, `JButton.doClick()`, a display | a model/controller split behind a view interface (Lab 04) |
| `System.setIn` / `System.setOut` | an `InputStream`/`PrintStream` (or an interface) passed in (Lab 05) |
| a running timer | a `tick()` separated from the scheduler (Lab 06) |
| a JVM that survives the test | a returned result instead of `System.exit` (Lab 08) |
| a real server, a fixed port, the internet | a port interface, plus a thin adapter tested on `localhost:0` (Lab 09) |
| a file in the project folder | a `Path` parameter and `@TempDir` (Lab 10) |
| a thread and `wait`/`notify` to feed GUI events into a loop | a model that is *called* once per event, with its state in fields (Lab 13) |
