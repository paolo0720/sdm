package lab04_gui_logic;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** Tic-tac-toe. X starts; three in a row (horizontal, vertical or diagonal) wins; a full board is a draw. */
public class TicTacToeFrame extends JFrame {
    private final JButton[][] cells = new JButton[3][3];
    private final JLabel status = new JLabel("X to move");
    private char current = 'X';
    private boolean over = false;

    public TicTacToeFrame() {
        super("Tic-tac-toe");
        JPanel grid = new JPanel(new GridLayout(3, 3));
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JButton button = new JButton(" ");
                int row = r;
                int col = c;
                button.addActionListener(e -> onClick(row, col));
                cells[r][c] = button;
                grid.add(button);
            }
        }
        add(grid, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(300, 330);
    }

    private void onClick(int r, int c) {
        if (over) {
            return;
        }
        if (!cells[r][c].getText().isBlank()) {
            status.setText("Cell taken");
            return;
        }
        cells[r][c].setText(String.valueOf(current));
        if (wins(current)) {
            status.setText(current + " wins");
            over = true;
            return;
        }
        if (full()) {
            status.setText("Draw");
            over = true;
            return;
        }
        current = current == 'X' ? 'O' : 'X';
        status.setText(current + " to move");
    }

    private boolean wins(char p) {
        for (int i = 0; i < 3; i++) {
            if (is(i, 0, p) && is(i, 1, p) && is(i, 2, p)) return true;
            if (is(0, i, p) && is(1, i, p) && is(2, i, p)) return true;
        }
        return (is(0, 0, p) && is(1, 1, p) && is(2, 2, p))
                || (is(0, 2, p) && is(1, 1, p) && is(2, 0, p));
    }

    private boolean is(int r, int c, char p) {
        return cells[r][c].getText().equals(String.valueOf(p));
    }

    private boolean full() {
        for (JButton[] row : cells) {
            for (JButton cell : row) {
                if (cell.getText().isBlank()) return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TicTacToeFrame().setVisible(true));
    }
}
