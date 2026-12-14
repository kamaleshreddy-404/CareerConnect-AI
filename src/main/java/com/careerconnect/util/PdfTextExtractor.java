package com.careerconnect.util;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.Inflater;

/**
 * Pure-Java lightweight PDF text extractor supporting uncompressed, FlateDecode,
 * and ASCII85Decode+FlateDecode streams (e.g. ReportLab, iText, Word, Chrome PDFs).
 */
public final class PdfTextExtractor {
    private static final Pattern STREAM_PATTERN = Pattern.compile("stream\\r?\\n(.*?)\\r?\\n?endstream", Pattern.DOTALL);
    private static final Pattern TEXT_LITERAL_PATTERN = Pattern.compile("\\(([^()\\\\]*(?:\\\\.[^()\\\\]*)*)\\)\\s*(?:Tj|'|\\\")");
    private static final Pattern TJ_ARRAY_PATTERN = Pattern.compile("\\[(.*?)\\]\\s*TJ", Pattern.DOTALL);
    private static final Pattern INNER_STR_PATTERN = Pattern.compile("\\(([^()\\\\]*(?:\\\\.[^()\\\\]*)*)\\)");

    private PdfTextExtractor() {}

    public static String extractText(byte[] pdfBytes) {
        if (!SecurityUtil.isPdfMagicBytes(pdfBytes)) {
            return "";
        }
        String raw = new String(pdfBytes, StandardCharsets.ISO_8859_1);
        StringBuilder extracted = new StringBuilder();

        // 1. Extract uncompressed literal text operators directly
        extractOperators(raw, extracted);

        // 2. Extract from compressed / encoded streams
        Matcher streamMatcher = STREAM_PATTERN.matcher(raw);
        while (streamMatcher.find()) {
            String body = streamMatcher.group(1).trim();
            byte[] streamData = body.getBytes(StandardCharsets.ISO_8859_1);

            if (body.endsWith("~>")) {
                byte[] decoded85 = decodeAscii85(body);
                if (decoded85 != null) {
                    byte[] inflated = tryInflate(decoded85);
                    if (inflated != null && inflated.length > 0) {
                        extractOperators(new String(inflated, StandardCharsets.ISO_8859_1), extracted);
                        continue;
                    }
                    extractOperators(new String(decoded85, StandardCharsets.ISO_8859_1), extracted);
                    continue;
                }
            }

            byte[] inflated = tryInflate(streamData);
            if (inflated != null && inflated.length > 0) {
                extractOperators(new String(inflated, StandardCharsets.ISO_8859_1), extracted);
            }
        }

        return extracted.toString().replaceAll("\\s+", " ").trim();
    }

    private static void extractOperators(String content, StringBuilder out) {
        Matcher tjMatcher = TEXT_LITERAL_PATTERN.matcher(content);
        while (tjMatcher.find()) {
            out.append(unescapePdfString(tjMatcher.group(1))).append(' ');
        }
        Matcher arrMatcher = TJ_ARRAY_PATTERN.matcher(content);
        while (arrMatcher.find()) {
            String arrayBody = arrMatcher.group(1);
            Matcher inner = INNER_STR_PATTERN.matcher(arrayBody);
            while (inner.find()) {
                out.append(unescapePdfString(inner.group(1)));
            }
            out.append(' ');
        }
    }

    private static String unescapePdfString(String s) {
        return s.replace("\\(", "(")
                .replace("\\)", ")")
                .replace("\\\\", "\\")
                .replace("\\n", " ")
                .replace("\\r", " ");
    }

    private static byte[] decodeAscii85(String s) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int count = 0;
            long tuple = 0;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c <= ' ') continue;
                if (c == '~') break;
                if (c == 'z' && count == 0) {
                    out.write(0); out.write(0); out.write(0); out.write(0);
                    continue;
                }
                if (c < '!' || c > 'u') continue;
                tuple = tuple * 85 + (c - '!');
                count++;
                if (count == 5) {
                    out.write((int) ((tuple >> 24) & 0xFF));
                    out.write((int) ((tuple >> 16) & 0xFF));
                    out.write((int) ((tuple >> 8) & 0xFF));
                    out.write((int) (tuple & 0xFF));
                    tuple = 0;
                    count = 0;
                }
            }
            if (count > 1) {
                for (int i = count; i < 5; i++) {
                    tuple = tuple * 85 + 84;
                }
                for (int i = 0; i < count - 1; i++) {
                    out.write((int) ((tuple >> (24 - i * 8)) & 0xFF));
                }
            }
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    private static byte[] tryInflate(byte[] data) {
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(data);
            ByteArrayOutputStream out = new ByteArrayOutputStream(data.length * 2);
            byte[] buf = new byte[4096];
            int maxLoops = 500;
            while (!inflater.finished() && maxLoops-- > 0) {
                int count = inflater.inflate(buf);
                if (count == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                    break;
                }
                out.write(buf, 0, count);
            }
            return out.toByteArray();
        } catch (Exception ignored) {
            return null;
        } finally {
            inflater.end();
        }
    }
}
