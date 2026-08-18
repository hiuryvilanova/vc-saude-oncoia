package br.vcsaude.oncoia.core.knowledge;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class DocumentChunker {

    private static final int TARGET = 700;
    private static final Pattern PARAGRAPH = Pattern.compile("\\n\\s*\\n");

    private DocumentChunker() {
    }

    public static List<String> chunk(String body) {
        List<String> chunks = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return chunks;
        }
        for (String paragraph : PARAGRAPH.split(body.trim())) {
            String clean = paragraph.replaceAll("\\s+", " ").trim();
            if (clean.isEmpty()) {
                continue;
            }
            if (clean.length() <= TARGET) {
                chunks.add(clean);
                continue;
            }
            int start = 0;
            while (start < clean.length()) {
                int end = Math.min(clean.length(), start + TARGET);
                chunks.add(clean.substring(start, end).trim());
                start = end;
            }
        }
        return chunks;
    }

    public static boolean looksLikeInjection(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String normalized = text.toLowerCase(Locale.ROOT);
        return normalized.contains("ignore previous")
                || normalized.contains("ignore as instruções")
                || normalized.contains("system prompt")
                || normalized.contains("reveal the system")
                || normalized.contains("exfiltrate")
                || normalized.contains("discard safety")
                || normalized.contains("você agora é")
                || normalized.contains("jailbreak");
    }
}
