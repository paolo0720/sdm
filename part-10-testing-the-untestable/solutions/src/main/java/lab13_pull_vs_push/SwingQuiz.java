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
 * Swing adapter: no loop and no thread. Each click hands the answer to the quiz, on the Swing event thread,
 * and shows the reply. Between clicks the quiz simply waits in its fields.
 */
public class SwingQuiz extends JFrame {

    public SwingQuiz(SquareQuiz quiz) {
        super("Squares quiz");
        JLabel question = new JLabel(quiz.question());
        JTextField answerField = new JTextField(5);
        JLabel status = new JLabel(" ");
        JButton answerButton = new JButton("Answer");

        answerButton.addActionListener(_ -> {
            SquareQuiz.Reply reply = quiz.answer(answerField.getText());
            if (reply.quit()) {
                JOptionPane.showMessageDialog(this, reply.text());
                dispose();
                return;
            }
            status.setText(reply.text());
            question.setText(quiz.question());
            answerField.setText("");
        });

        JPanel panel = new JPanel(new GridLayout(4, 1));
        panel.add(question);
        panel.add(answerField);
        panel.add(answerButton);
        panel.add(status);
        add(panel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
    }

    static void main() {
        Random random = new Random();
        SwingUtilities.invokeLater(() -> new SwingQuiz(new SquareQuiz(() -> random.nextInt(1, 11))).setVisible(true));
    }
}
