package it.units.sdm.images;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ImageViewer {

    private final List<Picture> pictures;
    private final JLabel fullImage = new JLabel();

    public ImageViewer(List<Picture> pictures) {
        this.pictures = List.copyOf(pictures);
    }

    private JComponent thumbnailBar() {
        JPanel bar = new JPanel();
        for (Picture picture : pictures) {
            JButton button = new JButton(picture.thumbnail());
            button.setToolTipText(picture.name());
            button.addActionListener(_ -> fullImage.setIcon(new ImageIcon(picture.full())));
            bar.add(button);
        }
        return bar;
    }

    public void show() {
        JFrame frame = new JFrame("Image Viewer");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.add(new JScrollPane(fullImage), BorderLayout.CENTER);
        frame.add(thumbnailBar(), BorderLayout.SOUTH);
        frame.setSize(600, 800);
        frame.setVisible(true);

        GraphicsEnvironment graphicsEnvironment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] graphicsDevices = graphicsEnvironment.getScreenDevices();
        if (graphicsDevices.length > 1) {
            frame.setLocation(graphicsDevices[1].getDefaultConfiguration().getBounds().x, frame.getY());
        }
    }

}
