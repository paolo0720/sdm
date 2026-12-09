package lab13_pull_vs_push;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;
import java.util.Random;

/**
 * The same quiz with a window. The game loop of ConsoleQuiz was copied here, but a window does not
 * "read the next line": the answer arrives when the user clicks the button. To keep the loop,
 * it runs on its own thread and waits until the button hands over the text.
 */
public class SwingQuiz extends JFrame {
    private final JLabel question = new JLabel(" ");
    private final JTextField answerField = new JTextField(5);
    private final JLabel status = new JLabel(" ");
    private String pendingAnswer;

    public SwingQuiz() {
        super("Squares quiz");
        JButton answerButton = new JButton("Answer");
        answerButton.addActionListener(_ -> post(answerField.getText()));

        JPanel panel = new JPanel(new GridLayout(4, 1));
        panel.add(question);
        panel.add(answerField);
        panel.add(answerButton);
        panel.add(status);
        add(panel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();

        new Thread(this::gameLoop).start();
    }

    /** Called by the button, on the Swing event thread. */
    private synchronized void post(String text) {
        pendingAnswer = text;
        notify();
    }

    /** Called by the game loop, on its own thread: waits for the button. */
    private synchronized String waitForAnswer() throws InterruptedException {
        if (pendingAnswer == null) {
            wait();
        }
        String text = pendingAnswer;
        pendingAnswer = null;
        return text;
    }

    private void gameLoop() {
        Random random = new Random();
        int asked = 0;
        int right = 0;
        int n = random.nextInt(11);
        try {
            while (true) {
                question.setText("What is the square of " + n + "?");
                answerField.setText("");
                String line = waitForAnswer().trim();
                if ("0".equals(line)) {
                    JOptionPane.showMessageDialog(this, "You scored " + right + " out of " + asked);
                    dispose();
                    return;
                }
                int answer;
                try {
                    answer = Integer.parseInt(line);
                } catch (NumberFormatException e) {
                    status.setText("Not a number");
                    continue;
                }
                asked++;
                if (answer == n * n) {
                    right++;
                    status.setText("Right!");
                } else {
                    status.setText("Wrong, it was " + n * n);
                }
                n = random.nextInt(11);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void main() {
        SwingUtilities.invokeLater(() -> new SwingQuiz().setVisible(true));
    }
}
