package com.prueba.tecnica.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class PruebaTecnicaUtils {

    private static final Random RANDOM = new Random();

    private PruebaTecnicaUtils() {}

    public static String generateHash(String pan, LocalDate date) {
        try {
            String input = pan + date.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    public static String maskPan(String pan) {
        int maskLength = pan.length() - 10;
        return pan.substring(0, 6) + "*".repeat(maskLength) + pan.substring(pan.length() - 4);
    }

    public static int generateValidationNumber() {
        return RANDOM.nextInt(100) + 1;
    }
}
