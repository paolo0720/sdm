package lab04_gui_logic;

/** What the controller needs from a screen. Swing implements it in production, a fake in tests. */
public interface GameView {
    void showMark(int r, int c, char mark);

    void showStatus(String text);
}
