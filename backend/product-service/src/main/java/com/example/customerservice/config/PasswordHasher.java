package com.example.customerservice.config;

import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(derived);
    }

    public static boolean matches(String password, String encoded) {
        if (password == null || encoded == null || !encoded.contains(":")) {
            return false;
        }
        try {
            String[] parts = encoded.split(":", 2);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            return java.security.MessageDigest.isEqual(expected,
                    derive(password, Base64.getDecoder().decode(parts[0])));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception exception) {
            throw new IllegalStateException("Không thể tạo mã băm mật khẩu.", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
