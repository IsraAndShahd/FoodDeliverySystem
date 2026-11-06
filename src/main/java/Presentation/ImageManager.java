package Presentation;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class ImageManager {
    private static final String IMAGE_FOLDER = "data/images";

   
    private static File imageFolder() {
        File directory = new File(System.getProperty("user.dir"));
        for (int i = 0; i < 5 && directory != null; i++) {
            File candidate = new File(directory, IMAGE_FOLDER);
            if (candidate.isDirectory()) return candidate;
            directory = directory.getParentFile();
        }
        return new File(IMAGE_FOLDER);
    }

    private static File file(String type, int id) {
        if (!"items".equals(type) && !"restaurants".equals(type)) {
            throw new IllegalArgumentException("Unknown image type: " + type);
        }
        return new File(new File(imageFolder(), type), id + ".png");
    }

    public static File choose(JPanel parent) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) return null;
        File selected = chooser.getSelectedFile();
        try {
            if (ImageIO.read(selected) == null) {
                JOptionPane.showMessageDialog(parent, "Please choose a valid image.");
                return null;
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Cannot read image: " + e.getMessage());
            return null;
        }
        return selected;
    }

    public static void save(File selected, String type, int id) throws IOException {
        if (selected == null) return;
        BufferedImage image = ImageIO.read(selected);
        if (image == null) throw new IOException("Invalid image.");
        File target = file(type, id);
        Files.createDirectories(target.toPath().getParent());
        if (!ImageIO.write(image, "png", target)) {
            throw new IOException("Cannot save PNG image.");
        }
    }

    
    public static ImageIcon icon(String type, int id, int width, int height) {
        return iconFit(type, id, width, height);
    }

    public static ImageIcon iconFit(String type, int id, int width, int height) {
        if (width <= 0 || height <= 0) return null;
        File source = file(type, id);
        if (!source.isFile()) return null;
        try {
            BufferedImage image = ImageIO.read(source);
            if (image == null) return null;
            BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = result.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            double scale = Math.min((double) width / image.getWidth(),
                    (double) height / image.getHeight());
            int scaledWidth = Math.max(1, (int) Math.round(image.getWidth() * scale));
            int scaledHeight = Math.max(1, (int) Math.round(image.getHeight() * scale));
            g.drawImage(image, (width - scaledWidth) / 2, (height - scaledHeight) / 2,
                    scaledWidth, scaledHeight, null);
            g.dispose();
            return new ImageIcon(result);
        } catch (IOException e) {
            System.err.println("Violet cannot read image: " + source + " (" + e.getMessage() + ")");
            return null;
        }
    }

    public static void remove(String type, int id) {
        File target = file(type, id);
        if (target.exists() && !target.delete()) {
            System.err.println("Violet cannot delete image: " + target);
        }
    }
}
