package com.careerconnect.util;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal pure-Java PDF 1.4 report generator using built-in Helvetica fonts.
 * Produces clean, portable ATS analysis PDF reports with zero external dependencies.
 */
public final class SimplePdfWriter {

    private SimplePdfWriter() {}

    public static byte[] createTextReportPdf(String title, List<String> lines) {
        List<String> wrapped = wrapLines(lines, 88);
        List<List<String>> pages = new ArrayList<>();
        int maxLinesPerPage = 44;
        for (int i = 0; i < wrapped.size(); i += maxLinesPerPage) {
            pages.add(wrapped.subList(i, Math.min(wrapped.size(), i + maxLinesPerPage)));
        }
        if (pages.isEmpty()) {
            pages.add(List.of(title != null ? title : "CareerConnect AI Report"));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(out, "%PDF-1.4\n");

        // Object 1: Catalog, Object 2: Pages, Object 3: Helvetica, Object 4: Helvetica-Bold
        int pageCount = pages.size();
        int firstPageObjId = 5;

        offsets.add(out.size());
        writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        for (int p = 0; p < pageCount; p++) {
            kids.append(firstPageObjId + p * 2).append(" 0 R ");
        }
        offsets.add(out.size());
        writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + pageCount + " >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        for (int p = 0; p < pageCount; p++) {
            int pageObjId = firstPageObjId + p * 2;
            int contentObjId = pageObjId + 1;

            StringBuilder stream = new StringBuilder();
            stream.append("BT\n");
            int y = 755;
            if (p == 0 && title != null && !title.isBlank()) {
                stream.append("/F2 15 Tf\n50 ").append(y).append(" Td\n(").append(escapePdf(title)).append(") Tj\n");
                y -= 24;
                stream.append("/F1 10 Tf\n");
            } else {
                stream.append("/F1 10 Tf\n50 ").append(y).append(" Td\n");
            }

            boolean firstLineOnPage = (p != 0 || title == null || title.isBlank());
            if (!firstLineOnPage) {
                stream.append("0 -24 Td\n");
            }
            for (String line : pages.get(p)) {
                String clean = escapePdf(line);
                if (firstLineOnPage) {
                    stream.append("(").append(clean).append(") Tj\n");
                    firstLineOnPage = false;
                } else {
                    stream.append("0 -15 Td\n(").append(clean).append(") Tj\n");
                }
            }
            stream.append("ET\n");
            byte[] streamBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

            offsets.add(out.size());
            writeAscii(out, pageObjId + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [ 0 0 612 792 ] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentObjId + " 0 R >>\nendobj\n");

            offsets.add(out.size());
            writeAscii(out, contentObjId + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
            out.writeBytes(streamBytes);
            writeAscii(out, "endstream\nendobj\n");
        }

        int xrefOffset = out.size();
        writeAscii(out, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int off : offsets) {
            writeAscii(out, String.format("%010d 00000 n \n", off));
        }
        writeAscii(out, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static List<String> wrapLines(List<String> rawLines, int maxWidth) {
        List<String> result = new ArrayList<>();
        if (rawLines == null) return result;
        for (String line : rawLines) {
            if (line == null || line.isEmpty()) {
                result.add("");
                continue;
            }
            String remaining = line.replace('\t', ' ');
            while (remaining.length() > maxWidth) {
                int split = remaining.lastIndexOf(' ', maxWidth);
                if (split <= 10) split = maxWidth;
                result.add(remaining.substring(0, split).trim());
                remaining = remaining.substring(split).trim();
            }
            result.add(remaining);
        }
        return result;
    }

    private static String escapePdf(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 32 || c > 126) {
                sb.append(' ');
                continue;
            }
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) {
        out.writeBytes(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
