package com.smartreviser.csv;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Generic CSV read/write utility.
 *
 * Rules:
 *  - Fields are comma-separated.
 *  - Fields containing a comma, double-quote, or newline are wrapped in double-quotes.
 *  - A double-quote inside a quoted field is escaped as two double-quotes ("").
 *  - The first row of every file is a header row (skipped on read).
 */
public class CSVHelper {

    private CSVHelper() {}

    // ------------------------------------------------------------------ read

    /**
     * Reads all data rows from a CSV file.
     * Returns an empty list if the file does not exist.
     *
     * @param filePath path to the CSV file
     * @return list of rows; each row is an array of field values
     */
    public static List<String[]> readAll(String filePath) {
        List<String[]> rows = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return rows;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // skip header
                if (line.trim().isEmpty()) continue;
                rows.add(parseLine(line));
            }
        } catch (IOException e) {
            System.err.println("[CSVHelper] Error reading " + filePath + ": " + e.getMessage());
        }
        return rows;
    }

    // ----------------------------------------------------------------- write

    /**
     * Writes (overwrites) a CSV file with the given header and rows.
     *
     * @param filePath path to the CSV file (created if missing)
     * @param header   column names
     * @param rows     data rows
     */
    public static void writeAll(String filePath, String[] header, List<String[]> rows) {
        ensureParentDir(filePath);
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            pw.println(buildLine(header));
            for (String[] row : rows) {
                pw.println(buildLine(row));
            }
        } catch (IOException e) {
            System.err.println("[CSVHelper] Error writing " + filePath + ": " + e.getMessage());
        }
    }

    /**
     * Appends a single row to an existing CSV file.
     * If the file does not exist it is created with the given header first.
     *
     * @param filePath path to the CSV file
     * @param header   column names (used only when creating a new file)
     * @param row      data row to append
     */
    public static void appendRow(String filePath, String[] header, String[] row) {
        ensureParentDir(filePath);
        File file = new File(filePath);
        boolean needsHeader = !file.exists() || file.length() == 0;
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
            if (needsHeader) pw.println(buildLine(header));
            pw.println(buildLine(row));
        } catch (IOException e) {
            System.err.println("[CSVHelper] Error appending to " + filePath + ": " + e.getMessage());
        }
    }

    // -------------------------------------------------------- file existence

    /**
     * Ensures the CSV file exists; creates it with only the header row if not.
     */
    public static void initFile(String filePath, String[] header) {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            writeAll(filePath, header, new ArrayList<>());
        }
    }

    // -------------------------------------------------- parsing / formatting

    /**
     * Parses a single CSV line respecting RFC-4180 quoting rules.
     */
    public static String[] parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++; // skip escaped quote
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        fields.add(sb.toString());
        return fields.toArray(new String[0]);
    }

    /**
     * Builds a single CSV line from an array of field values,
     * quoting fields that contain special characters.
     */
    public static String buildLine(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            String f = fields[i] == null ? "" : fields[i];
            if (f.contains(",") || f.contains("\"") || f.contains("\n")) {
                sb.append('"').append(f.replace("\"", "\"\"")).append('"');
            } else {
                sb.append(f);
            }
        }
        return sb.toString();
    }

    // --------------------------------------------------------------- helpers

    private static void ensureParentDir(String filePath) {
        File parent = new File(filePath).getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
    }
}
