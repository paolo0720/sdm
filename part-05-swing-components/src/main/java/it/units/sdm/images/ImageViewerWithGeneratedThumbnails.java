package it.units.sdm.images;

import javax.swing.*;
import java.io.IOException;
import java.util.List;

public class ImageViewerWithGeneratedThumbnails {

    static void main() throws IOException {
        List<Picture> pictures = FlowerPictures.loadWithGeneratedThumbnails();
        SwingUtilities.invokeLater(() -> new ImageViewer(pictures).show());
    }

}
