package lab04_gui_logic;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** A humble view: it draws and forwards clicks. There is nothing left in here worth unit-testing. */
public class TicTacToeFrame extends JFrame implements GameView {

    /** Receives the clicks. */
    public interface CellClickHandler {
        void clicked(int r, int c);
    }

    private final JButton[][] cells = new JButton[3][3];
    private final JLabel status = new JLabel("X to move");
    private CellClickHandler handler = (r, c) -> { };

    public TicTacToeFrame() {
        super("Tic-tac-toe");
        JPanel grid = new JPanel(new GridLayout(3, 3));
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JButton button = new JButton(" ");
                int row = r;
                int col = c;
                button.addActionListener(e -> handler.clicked(row, col));
                cells[r][c] = button;
                grid.add(button);
            }
        }
        add(grid, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(300, 330);
    }

    public void onCellClicked(CellClickHandler handler) {
        this.handler = handler;
    }

    @Override
    public void showMark(int r, int c, char mark) {
        cells[r][c].setText(String.valueOf(mark));
    }

    @Override
    public void showStatus(String text) {
        status.setText(text);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TicTacToeFrame frame = new TicTacToeFrame();
            GameController controller = new GameController(new TicTacToe(), frame);
            frame.onCellClicked(controller::onCellClicked);
            frame.setVisible(true);
        });
    }
}
