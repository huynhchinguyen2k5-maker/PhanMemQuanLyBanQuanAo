package qlquanao.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public class ImageUtil {

    public static ImageIcon loadImage(String relativeOrAbsolutePath, int width, int height) {
        if (relativeOrAbsolutePath != null && !relativeOrAbsolutePath.trim().isEmpty()) {
            File imgFile = new File(relativeOrAbsolutePath);
            if (imgFile.exists() && imgFile.isFile()) {
                try {
                    BufferedImage originalImage = ImageIO.read(imgFile);
                    if (originalImage != null) {
                        Image scaled = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                        return new ImageIcon(scaled);
                    }
                } catch (Exception e) {
                    System.err.println("Lỗi đọc ảnh sản phẩm: " + e.getMessage());
                }
            }
        }
        return createPlaceholder(width, height);
    }

    public static ImageIcon createPlaceholder(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(235, 238, 242));
        g2.fillRect(0, 0, width, height);
        g2.setColor(new Color(180, 185, 195));
        g2.drawRect(0, 0, width - 1, height - 1);
        g2.setColor(new Color(120, 130, 145));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(11, width / 10)));
        String text = "No Image";
        int strW = g2.getFontMetrics().stringWidth(text);
        int strH = g2.getFontMetrics().getAscent();
        g2.drawString(text, (width - strW) / 2, (height + strH) / 2 - 2);
        g2.dispose();
        return new ImageIcon(img);
    }
}
