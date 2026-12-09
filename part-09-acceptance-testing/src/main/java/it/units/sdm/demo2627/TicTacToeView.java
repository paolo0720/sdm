package it.units.sdm.demo2627;

import it.units.sdm.acceptance.Position;

import java.util.Map;

public interface TicTacToeView {

    void show();

    void close();

    void displayMessage(String message);

    void displayGrid(Map grid);

    void strike(it.units.sdm.acceptance.Position start, Position end);

}
