package lab04_gui_logic;

/** The rules only. No Swing, no Strings for the user: plain state and an outcome per move. */
public class TicTacToe {

    public enum Outcome { NEXT_TURN, CELL_TAKEN, WIN, DRAW, GAME_OVER }

    private final char[][] grid = new char[3][3];
    private char current = 'X';
    private boolean over = false;

    public char currentPlayer() {
        return current;
    }

    public Outcome play(int r, int c) {
        if (over) {
            return Outcome.GAME_OVER;
        }
        if (grid[r][c] != 0) {
            return Outcome.CELL_TAKEN;
        }
        grid[r][c] = current;
        if (wins(current)) {
            over = true;
            return Outcome.WIN;
        }
        if (full()) {
            over = true;
            return Outcome.DRAW;
        }
        current = current == 'X' ? 'O' : 'X';
        return Outcome.NEXT_TURN;
    }

    private boolean wins(char p) {
        for (int i = 0; i < 3; i++) {
            if (grid[i][0] == p && grid[i][1] == p && grid[i][2] == p) {
                return true;
            }
            if (grid[0][i] == p && grid[1][i] == p && grid[2][i] == p) {
                return true;
            }
        }
        return (grid[0][0] == p && grid[1][1] == p && grid[2][2] == p)
                || (grid[0][2] == p && grid[1][1] == p && grid[2][0] == p);
    }

    private boolean full() {
        for (char[] row : grid) {
            for (char cell : row) {
                if (cell == 0) return false;
            }
        }
        return true;
    }
}
