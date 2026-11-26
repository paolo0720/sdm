package it.units.sdm.images;

import javax.swing.Icon;
import java.awt.image.BufferedImage;

public record Picture(String name, BufferedImage full, Icon thumbnail) {
}
