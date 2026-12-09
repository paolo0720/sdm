package lab06_game_loop;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.Graphics;

/** A ball bouncing inside a box, counting how many times it hits a wall. */
public class BouncingBallPanel extends JPanel {
    static final int WIDTH = 400;
    static final int HEIGHT = 300;
    static final int SIZE = 20;

    private int x = 50;
    private int y = 50;
    private int vx = 3;
    private int vy = 2;
    private int bounces = 0;

    public BouncingBallPanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        new Timer(16, _ -> {
            x += vx;
            y += vy;
            if (x < 0 || x > getWidth() - SIZE) {
                vx = -vx;
                bounces++;
            }
            if (y < 0 || y > getHeight() - SIZE) {
                vy = -vy;
                bounces++;
            }
            repaint();
        }).start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.fillOval(x, y, SIZE, SIZE);
        g.drawString("Bounces: " + bounces, 10, 20);
    }

    static void main() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Bouncing ball");
            frame.add(new BouncingBallPanel());
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
