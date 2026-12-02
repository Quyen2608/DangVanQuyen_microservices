package employee_service;

import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class PasswordHasher {
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() { }

    static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(derive(password, salt));
    }

    static boolean matches(String password, String encoded) {
        if (password == null || encoded == null || !encoded.contains(":")) return false;
        try {
            String[] parts = encoded.split(":", 2);
            return java.security.MessageDigest.isEqual(Base64.getDecoder().decode(parts[1]),
                    derive(password, Base64.getDecoder().decode(parts[0])));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception exception) {
            throw new IllegalStateException("Không thể tạo mã băm mật khẩu.", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
