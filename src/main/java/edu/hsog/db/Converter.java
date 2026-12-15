package edu.hsog.db;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.swing.ImageIcon;
import javax.swing.Icon;


public class Converter {

    // Keep the original WebP bytes, not just the scaled Swing preview.
    private static final class WebpIcon extends ImageIcon {
        private final byte[] original;

        WebpIcon(Image preview, byte[] original) {
            super(preview);
            this.original = original;
        }
    }

    public static Icon loadIconFromFile(String path) {
        try {
            return decodeCover(Files.readAllBytes(Path.of(path)), true);
        } catch (IOException | IllegalArgumentException ex) {
            Logger.getLogger(Converter.class.getName()).log(Level.WARNING, path, ex);
            return null;
        }
    }

    private static ImageIcon decodeCover(byte[] bytes, boolean fromFile) throws IOException {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Unbekanntes Bildformat");
            ImageReader reader = readers.next();
            try {
                boolean webp = "WebP".equalsIgnoreCase(reader.getFormatName());
                reader.setInput(input);
                BufferedImage image = reader.read(0);
                if (!fromFile && !webp) return new ImageIcon(image);

                double scale = 250.0 / Math.max(image.getWidth(), image.getHeight());
                Image preview = image.getScaledInstance(Math.max(1, (int) (image.getWidth() * scale)),
                        Math.max(1, (int) (image.getHeight() * scale)), Image.SCALE_DEFAULT);
                return webp ? new WebpIcon(preview, bytes) : new ImageIcon(preview);
            } finally {
                reader.dispose();
            }
        }
    }

    public static ImageIcon image2ImageIcon(Image i) {
        if (i == null) return null;

        ImageIcon ic = new ImageIcon(i);
        return ic;
    }

    public static Image imageIcon2Image(ImageIcon ic) {
        if (ic == null) return null;

        Image i = ic.getImage();
        return i;
    }

    public static Blob imageIcon2Blob(ImageIcon myImageIcon, Connection con) {
        if (myImageIcon == null) return null;
        Blob myBlob = null;

        try {

            byte[] myByteArray;
            if (myImageIcon instanceof WebpIcon webp) {
                myByteArray = webp.original;
            } else {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                ImageIO.write(iconToBufferedImage(myImageIcon), "png", output);
                myByteArray = output.toByteArray();
            }
            myBlob = con.createBlob();
            myBlob.setBytes(1, myByteArray);
        } catch (Exception ex) {
            Logger.getLogger(Converter.class.getName()).log(Level.SEVERE, null, ex);
        }
        return myBlob;
    }

    public static Blob icon2Blob(Icon myIcon, Connection con) {
        return imageIcon2Blob((ImageIcon) myIcon, con);
    }

    public static ImageIcon blob2ImageIcon(Blob myBlob) {

        if (myBlob == null) return null;

        ImageIcon myImageIcon = null;
        try {
            byte[] byteArray = myBlob.getBytes((long) 1, (int) myBlob.length());
            myImageIcon = decodeCover(byteArray, false);

        } catch (SQLException | IOException | IllegalArgumentException ex) {
            Logger.getLogger(Converter.class.getName()).log(Level.SEVERE, null, ex);
        }
        return myImageIcon;
    }

    public static Icon blob2Icon(Blob myBlob) {
        return (Icon) blob2ImageIcon(myBlob);
    }

    public static BufferedImage iconToBufferedImage(Icon icon) {
        // Create a buffered image with the same dimensions as the icon
        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.createGraphics();

        // Paint the icon onto the buffered image
        icon.paintIcon(null, g, 0, 0);
        g.dispose();

        return image;
    }
}
