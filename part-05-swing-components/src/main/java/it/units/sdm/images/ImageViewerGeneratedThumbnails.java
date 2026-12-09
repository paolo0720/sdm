package it.units.sdm.images;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class ImageViewer {

    private final ImageIcon daisyFull;
    private final ImageIcon daisyThumb;
    private final ImageIcon irisFull;
    private final ImageIcon irisThumb;
    private final ImageIcon roseFull;
    private final ImageIcon roseThumb;
    private final ImageIcon tulipFull;
    private final ImageIcon tulipThumb;

    private JLabel viewer;

    public ImageViewer() throws IOException {
        this.daisyFull = new ImageIcon(ImageIO.read(getClass().getResource("daisy.png")));
        this.daisyThumb = new ImageIcon(ImageIO.read(getClass().getResource("daisy-64.png")));
        this.irisFull = new ImageIcon(ImageIO.read(getClass().getResource("iris.png")));
        this.irisThumb = new ImageIcon(ImageIO.read(getClass().getResource("iris-64.png")));
        this.roseFull = new ImageIcon(ImageIO.read(getClass().getResource("rose.png")));
        this.roseThumb = new ImageIcon(ImageIO.read(getClass().getResource("rose-64.png")));
        this.tulipFull = new ImageIcon(ImageIO.read(getClass().getResource("tulip.png")));
        this.tulipThumb = new ImageIcon(ImageIO.read(getClass().getResource("tulip-64.png")));
    }

    private JComponent viewer() {
        this.viewer = new JLabel();
        return viewer;
    }

    private JComponent thumbnails() {
        JPanel thumbnails = new JPanel();
        JButton daisy = new JButton(daisyThumb);
        daisy.addActionListener(e -> viewer.setIcon(daisyFull));
        thumbnails.add(daisy);

        JButton iris = new JButton(irisThumb);
        iris.addActionListener(e -> viewer.setIcon(irisFull));
        thumbnails.add(iris);

        JButton rose = new JButton(roseThumb);
        rose.addActionListener(e -> viewer.setIcon(roseFull));
        thumbnails.add(rose);

        JButton tulip = new JButton(tulipThumb);
        tulip.addActionListener(e -> viewer.setIcon(tulipFull));
        thumbnails.add(tulip);

        return thumbnails;
    }

    private void show() {
        JFrame frame = new JFrame("Image Viewer");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.add(viewer(), BorderLayout.CENTER);
        frame.add(thumbnails(), BorderLayout.SOUTH);
    }

    static void main() {
        SwingUtilities.invokeLater(() -> {
            try {
                new ImageViewer().show();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

}
