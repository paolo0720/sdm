package lab04_gui_logic;

import org.junit.jupiter.api.Test;

import static lab04_gui_logic.TicTacToe.Outcome.CELL_TAKEN;
import static lab04_gui_logic.TicTacToe.Outcome.DRAW;
import static lab04_gui_logic.TicTacToe.Outcome.GAME_OVER;
import static lab04_gui_logic.TicTacToe.Outcome.NEXT_TURN;
import static lab04_gui_logic.TicTacToe.Outcome.WIN;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TicTacToeTest {

    /** Plays the moves given as row,col pairs and returns the outcome of the last one. */
    private static TicTacToe.Outcome playAll(TicTacToe game, int... rowCols) {
        TicTacToe.Outcome last = null;
        for (int i = 0; i < rowCols.length; i += 2) {
            last = game.play(rowCols[i], rowCols[i + 1]);
        }
        return last;
    }

    @Test
    void xStartsAndPlayersAlternate() {
        TicTacToe game = new TicTacToe();
        assertEquals('X', game.currentPlayer());
        assertEquals(NEXT_TURN, game.play(0, 0));
        assertEquals('O', game.currentPlayer());
    }

    @Test
    void anOccupiedCellIsRefusedAndTheTurnDoesNotChange() {
        TicTacToe game = new TicTacToe();
        game.play(1, 1);
        assertEquals(CELL_TAKEN, game.play(1, 1));
        assertEquals('O', game.currentPlayer());
    }

    @Test
    void threeInARowWins() {
        //            X     O     X     O     X
        assertEquals(WIN, playAll(new TicTacToe(), 0, 0, 1, 0, 0, 1, 1, 1, 0, 2));
    }

    @Test
    void threeInAColumnWins() {
        assertEquals(WIN, playAll(new TicTacToe(), 0, 0, 0, 1, 1, 0, 1, 1, 2, 0));
    }

    @Test
    void theAntiDiagonalWins() {
        assertEquals(WIN, playAll(new TicTacToe(), 0, 2, 0, 0, 1, 1, 0, 1, 2, 0));
    }

    @Test
    void aFullBoardWithoutLinesIsADraw() {
        // X O X / X O O / O X X
        assertEquals(DRAW, playAll(new TicTacToe(), 0, 0, 0, 1, 0, 2, 1, 1, 1, 0, 1, 2, 2, 1, 2, 0, 2, 2));
    }

    @Test
    void noMovesAfterTheGameIsOver() {
        TicTacToe game = new TicTacToe();
        playAll(game, 0, 0, 1, 0, 0, 1, 1, 1, 0, 2);
        assertEquals(GAME_OVER, game.play(2, 2));
    }
}
