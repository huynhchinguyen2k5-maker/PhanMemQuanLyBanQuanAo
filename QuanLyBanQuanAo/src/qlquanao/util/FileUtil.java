package qlquanao.util;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class FileUtil {

    public static boolean openFile(File file) {
        if (file == null || !file.exists()) {
            return false;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
                return true;
            } else {
                // Fallback on Windows
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    new ProcessBuilder("cmd", "/c", "start", '\"' + file.getAbsolutePath() + '\"').start();
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("Không thể mở file tự động: " + e.getMessage());
        }
        return false;
    }

    public static String copyProductImage(File sourceFile, int productId) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            return null;
        }
        File targetDir = new File("data/product_images");
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }
        String fileName = sourceFile.getName();
        String ext = "";
        int dotIdx = fileName.lastIndexOf('.');
        if (dotIdx > 0) {
            ext = fileName.substring(dotIdx);
        }
        String newFileName = "sp_" + productId + "_" + System.currentTimeMillis() + ext;
        File targetFile = new File(targetDir, newFileName);
        Files.copy(sourceFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return "data/product_images/" + newFileName;
    }
}
