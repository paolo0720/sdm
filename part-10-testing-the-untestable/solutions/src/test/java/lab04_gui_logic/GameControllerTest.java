package lab04_gui_logic;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameControllerTest {

    /** A fake view that records what it was asked to show. */
    private static class RecordingView implements GameView {
        final List<String> shown = new ArrayList<>();

        @Override
        public void showMark(int r, int c, char mark) {
            shown.add(mark + "@" + r + "," + c);
        }

        @Override
        public void showStatus(String text) {
            shown.add(text);
        }
    }

    private final RecordingView view = new RecordingView();
    private final GameController controller = new GameController(new TicTacToe(), view);

    @Test
    void aClickShowsTheMarkAndWhoIsNext() {
        controller.onCellClicked(1, 1);
        assertEquals(List.of("X@1,1", "O to move"), view.shown);
    }

    @Test
    void clickingAnOccupiedCellShowsAnError() {
        controller.onCellClicked(1, 1);
        controller.onCellClicked(1, 1);
        assertEquals("Cell taken", view.shown.getLast());
    }

    @Test
    void theWinnerIsAnnouncedAndFurtherClicksAreIgnored() {
        int[][] moves = {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}};
        for (int[] m : moves) {
            controller.onCellClicked(m[0], m[1]);
        }
        assertEquals(List.of("X@0,2", "X wins"), view.shown.subList(view.shown.size() - 2, view.shown.size()));

        int before = view.shown.size();
        controller.onCellClicked(2, 2);
        assertEquals(before, view.shown.size());
    }
}
