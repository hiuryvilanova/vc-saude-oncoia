package br.vcsaude.oncoia.core.knowledge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HashEmbedding {

    public static final int DIMENSIONS = 64;
    public static final String MODEL_KEY = "hash-embed-demo";
    public static final String MODEL_VERSION = "0.1.0-demo";

    private HashEmbedding() {
    }

    public static float[] embed(String text) {
        double[] raw = new double[DIMENSIONS];
        for (String token : tokenize(text)) {
            byte[] hash = sha256(token);
            int index = ((hash[0] & 0xff) << 8 | (hash[1] & 0xff)) % DIMENSIONS;
            raw[index] += (hash[2] & 1) == 0 ? 1.0 : -1.0;
        }
        double norm = 0;
        for (double value : raw) {
            norm += value * value;
        }
        norm = Math.sqrt(norm);
        float[] vector = new float[DIMENSIONS];
        if (norm == 0) {
            vector[0] = 1f;
            return vector;
        }
        for (int i = 0; i < DIMENSIONS; i++) {
            vector[i] = (float) (raw[i] / norm);
        }
        return vector;
    }

    public static String toVectorLiteral(float[] vector) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(vector[i]);
        }
        return builder.append(']').toString();
    }

    public static List<String> tokenize(String text) {
        String[] parts = text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+");
        List<String> tokens = new ArrayList<>();
        for (String part : parts) {
            if (part.length() >= 2) {
                tokens.add(part);
            }
        }
        return tokens;
    }

    public static String sha256Hex(String value) {
        byte[] digest = sha256(value);
        StringBuilder builder = new StringBuilder(digest.length * 2);
        for (byte item : digest) {
            builder.append(String.format("%02x", item));
        }
        return builder.toString();
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
