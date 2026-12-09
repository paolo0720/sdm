package lab04_gui_logic;

/** Translates clicks into moves and outcomes into view updates. No Swing imports. */
public class GameController {
    private final TicTacToe game;
    private final GameView view;

    public GameController(TicTacToe game, GameView view) {
        this.game = game;
        this.view = view;
    }

    public void onCellClicked(int r, int c) {
        char player = game.currentPlayer();
        switch (game.play(r, c)) {
            case CELL_TAKEN -> view.showStatus("Cell taken");
            case GAME_OVER -> { }
            case WIN -> {
                view.showMark(r, c, player);
                view.showStatus(player + " wins");
            }
            case DRAW -> {
                view.showMark(r, c, player);
                view.showStatus("Draw");
            }
            case NEXT_TURN -> {
                view.showMark(r, c, player);
                view.showStatus(game.currentPlayer() + " to move");
            }
        }
    }
}
