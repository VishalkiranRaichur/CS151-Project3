package utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class EncryptionUtil {
    // This is NOT strong security encryption.
    // It is a simple reversible approach for class extra credit:
    // XOR with a small key, then Base64 to make it easy to copy/paste.
    private static final String KEY = "CS151";

    public static String encrypt(String plainText) {
        if (plainText == null) {
            return "";
        }

        byte[] input = plainText.getBytes(StandardCharsets.UTF_8);
        byte[] xored = xor(input, KEY.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(xored);
    }

    public static String decrypt(String cipherText) {
        if (cipherText == null || cipherText.trim().isEmpty()) {
            return "";
        }

        byte[] decoded = Base64.getDecoder().decode(cipherText.trim());
        byte[] output = xor(decoded, KEY.getBytes(StandardCharsets.UTF_8));
        return new String(output, StandardCharsets.UTF_8);
    }

    private static byte[] xor(byte[] data, byte[] key) {
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            out[i] = (byte) (data[i] ^ key[i % key.length]);
        }
        return out;
    }
}

