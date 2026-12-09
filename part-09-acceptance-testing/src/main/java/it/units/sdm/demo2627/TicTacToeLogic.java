package it.units.sdm.demo2627;

import it.units.sdm.acceptance.Position;

import java.util.HashMap;
import java.util.Map;

import static it.units.sdm.acceptance.Position.CENTER;
import static it.units.sdm.acceptance.Position.NW;

public class TicTacToeLogic {

    private final TicTacToeView view;
    private Map grid = new HashMap();

    public TicTacToeLogic(TicTacToeView view) {
        this.view = view;
    }

    public void start() {
        view.show();
        view.displayGrid(Map.of());
        view.displayMessage("Player X is your turn");
    }

    public void playerXMark(Position position) {
        if (grid.containsKey(position)) {
            view.displayMessage("Invalid move, player X is your turn");
        } else {
        grid.put(position, "X");
        view.displayGrid(grid);
        view.displayMessage("Player O is your turn");
    }}


    public void playerOMark(Position position) {
        grid.put(position, "O");
        view.displayGrid(grid);
        view.displayMessage("Player X is your turn");
    }
}
