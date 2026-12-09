package it.units.sdm.demo2526;

import it.units.sdm.acceptance.Position;
import it.units.sdm.demo2627.TicTacToeLogic;
import it.units.sdm.demo2627.TicTacToeView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static it.units.sdm.acceptance.Position.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AcceptanceTest {

    private TicTacToeLogic logic;
    private TicTacToeViewSpy view;

    @BeforeEach
    void setUp() {
        view = new TicTacToeViewSpy();
        logic = new TicTacToeLogic(view);
    }

    @Test
    void testPlayerXPlacesThreeXInARow() {
        whenStart().verifyWindowOpened().verifyGridEmpty().verifyMessage("Player X is your turn");
        whenPlayerXMark(NW).verifyGrid(Map.of(NW, "X")).verifyMessage("Player O is your turn");
        whenPlayerOMark(CENTER).verifyGrid(Map.of(NW, "X", CENTER, "O")).verifyMessage("Player X is your turn");
        whenPlayerXMark(SE).verifyGrid(Map.of(NW, "X", CENTER, "O", SE, "X")).verifyMessage("Player O is your turn");
        whenPlayerOMark(SW).verifyGrid(Map.of(NW, "X", CENTER, "O", SE, "X", SW, "O")).verifyMessage("Player X is your turn");

        whenPlayerXMark(SW).verifyGrid(Map.of(NW, "X", CENTER, "O", SE, "X", SW, "O")).verifyMessage("Invalid move, player X is your turn");


    }

    private AcceptanceTest whenPlayerOMark(Position position) {
        logic.playerOMark(position);
        return this;
    }

    private AcceptanceTest whenPlayerXMark(Position position) {
        logic.playerXMark(position);
        return this;
    }

    private AcceptanceTest verifyMessage(String expectedMessage) {
        assertEquals(expectedMessage, view.message);
        return this;
    }

    private AcceptanceTest verifyGridEmpty() {
        assertEquals(Map.of(), view.grid);
        return this;
    }

    private AcceptanceTest verifyGrid(Map expectedGrid) {
        assertEquals(expectedGrid, view.grid);
        return this;
    }

    private AcceptanceTest verifyWindowOpened() {
        assertTrue(view.opened, "View expected to be shown");
        return this;
    }

    private AcceptanceTest whenStart() {
        logic.start();
        return this;
    }

    private class TicTacToeViewSpy implements TicTacToeView {
        public boolean opened;
        public String message;
        private Map grid;

        @Override
        public void show() {
            opened = true;
        }

        @Override
        public void close() {

        }

        @Override
        public void displayMessage(String message) {
            this.message = message;
        }

        @Override
        public void displayGrid(Map grid) {
            this.grid = Map.copyOf(grid);
        }

        @Override
        public void strike(Position start, Position end) {

        }
    }
}
