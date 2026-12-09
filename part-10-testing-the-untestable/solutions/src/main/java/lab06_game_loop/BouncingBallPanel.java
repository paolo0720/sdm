package lab06_game_loop;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/** Humble shell: owns the timer, forwards each tick to the Ball, draws. Starts only when asked. */
public class BouncingBallPanel extends JPanel {
    static final int WIDTH = 400;
    static final int HEIGHT = 300;
    static final int SIZE = 20;

    private final BouncingBall ball;
    private final Timer timer;

    public BouncingBallPanel(BouncingBall ball) {
        this.ball = ball;
        this.timer = new Timer(16, _ -> {
            ball.tick();
            repaint();
        });
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ball.resizeBox(getWidth() - SIZE, getHeight() - SIZE);
            }
        });
    }

    public void start() {
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.fillOval(ball.x(), ball.y(), SIZE, SIZE);
        g.drawString("Bounces: " + ball.bounces(), 10, 20);
    }

    static void main() {
        SwingUtilities.invokeLater(() -> {
            BouncingBallPanel panel = new BouncingBallPanel(new BouncingBall(WIDTH - SIZE, HEIGHT - SIZE, 50, 50, 3, 2));
            JFrame frame = new JFrame("Bouncing ball");
            frame.add(panel);
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
            panel.start();
        });
    }
}
