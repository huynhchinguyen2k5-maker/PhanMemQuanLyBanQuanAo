package qlquanao.util;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltStr = Base64.getEncoder().encodeToString(salt);
        String hash = computeHash(plainPassword, saltStr);
        return saltStr + ":" + hash;
    }
    public static boolean verifyPassword(String plainPassword, String storedHashWithSalt) {
        if (plainPassword == null || storedHashWithSalt == null || !storedHashWithSalt.contains(":")) {
            return false;
        }
        String[] parts = storedHashWithSalt.split(":", 2);
        String saltStr = parts[0];
        String expectedHash = parts[1];
        String computedHash = computeHash(plainPassword, saltStr);
        return expectedHash.equals(computedHash);
    }
    private static String computeHash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes());
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Thuật toán SHA-256 không khả dụng", e);
        }
    }
}
