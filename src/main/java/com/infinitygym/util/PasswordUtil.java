package com.infinitygym.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Utilidad criptográfica estándar JDK 25 para hash seguro de contraseñas (PBKDF2WithHmacSHA256)
 * con compatibilidad para hashes SHA-256 del script semilla.
 */
public final class PasswordUtil {

    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {}

    public static String hashPassword(String plainPassword) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(plainPassword.toCharArray(), salt);
        return "pbkdf2:" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        if (storedHash.startsWith("pbkdf2:")) {
            String[] parts = storedHash.split(":");
            if (parts.length != 3) return false;
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = pbkdf2(plainPassword.toCharArray(), salt);
            return MessageDigest.isEqual(expected, actual);
        }
        if (storedHash.startsWith("sha256:")) {
            String expectedHex = storedHash.substring("sha256:".length());
            String actualHex = sha256Hex(plainPassword);
            return MessageDigest.isEqual(
                    expectedHex.toLowerCase().getBytes(StandardCharsets.UTF_8),
                    actualHex.getBytes(StandardCharsets.UTF_8)
            );
        }
        // Compatibilidad con hashes SHA-256 hex de 64 caracteres almacenados sin prefijo
        if (storedHash.matches("^[0-9a-fA-F]{64}$")) {
            String actualHex = sha256Hex(plainPassword);
            return MessageDigest.isEqual(
                    storedHash.toLowerCase().getBytes(StandardCharsets.UTF_8),
                    actualHex.getBytes(StandardCharsets.UTF_8)
            );
        }
        // Compatibilidad si un registro manual fue insertado sin prefijo en pruebas locales
        return storedHash.equals(plainPassword);
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Error generando hash PBKDF2", e);
        }
    }

    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }
}
