package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
        
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Build an inverted index from a text file using a HashMap for collection
 * and a post-processing step to sort keys alphabetically. Writes a simple
 * JSON-like output mapping terms to arrays of integer positions (0-based).
 */
public class InvertedIndex {

    // A small set of English stop words to ignore in the index output
    private static final Set<String> STOP_WORDS = Set.of(
            "a","an","and","are","as","at","be","by","for","from",
            "has","he","in","is","it","its","of","on","that","the",
            "to","was","were","will","with","they","you","your","i","we","our","us"
    );

    // Regex to find words allowing internal hyphens. We'll normalize input
    // first to remove fancy punctuation and convert to ASCII apostrophe.
    private static final Pattern WORD_PATTERN = Pattern.compile("[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*");

    /**
     * Build the inverted index from a Reader. Positions are counted per-token
     * (0-based) including stop words; stop words are simply not stored in the map.
     */
    public static Map<String, List<Integer>> buildIndex(Reader reader) throws IOException {
        HashMap<String, List<Integer>> map = new HashMap<>();

        try (BufferedReader br = new BufferedReader(reader)) {
            String line;
            int position = 0; // word position across the whole document
            while ((line = br.readLine()) != null) {
                // Normalize common curly apostrophes and other control characters
                line = normalizeLine(line);
                Matcher m = WORD_PATTERN.matcher(line);
                while (m.find()) {
                    String token = m.group();
                    String lower = token.toLowerCase();
                    // record position even for stop words; only store non-stop words
                    if (!STOP_WORDS.contains(lower)) {
                        map.computeIfAbsent(lower, k -> new ArrayList<>()).add(position);
                    }
                    position++;
                }
            }
        }

        return map;
    }

    private static String normalizeLine(String line) {
        if (line == null) return null;
        // Replace Unicode curly apostrophes with simple apostrophe, then remove
        // other punctuation except hyphens by replacing them with spaces.
        // We keep hyphens between letters/digits because they form single words.
        line = line.replace('\u2019', '\'').replace('\u2018', '\'');
        // Replace any character that's not letter, digit, whitespace or hyphen with space
        return line.replaceAll("[^A-Za-z0-9\\s-]", " ");
    }

    /**
     * Write the inverted index to a file in an ordered (alphabetical) fashion.
     * Uses a TreeMap to sort keys then writes a simple JSON-like representation.
     */
    public static void writeIndex(Path outFile, Map<String, List<Integer>> index) throws IOException {

        // Collect keys into a list and sort case-insensitively (post-processing step)
        List<String> keys = new ArrayList<>(index.keySet());
        keys.sort(String.CASE_INSENSITIVE_ORDER);

        // Optionally make sure each posting list is sorted and has no duplicates
        Map<String, List<Integer>> processed = new LinkedHashMap<>();
        for (String key : keys) {
            List<Integer> postings = index.get(key).stream().distinct().sorted().collect(Collectors.toList());
            processed.put(key, postings);
        }

        // Write to file
        try (BufferedWriter bw = Files.newBufferedWriter(outFile, StandardCharsets.UTF_8)) {
            bw.write("{");
            bw.newLine();
            int i = 0;
            int sz = processed.size();
            for (Map.Entry<String, List<Integer>> e : processed.entrySet()) {
                String key = e.getKey();
                List<Integer> vals = e.getValue();
                bw.write("  \""); bw.write(escapeJson(key)); bw.write("\": ");
                bw.write(valsToString(vals));
                if (++i < sz) bw.write(",");
                bw.newLine();
            }
            bw.write("}");
            bw.newLine();
        }
    }

    private static String valsToString(List<Integer> vals) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < vals.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(vals.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /**
     * Convenience: build index from path and write to out path.
     */
    public static void createIndexFile(Path inFile, Path outFile) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(inFile, StandardCharsets.UTF_8)) {
            Map<String, List<Integer>> idx = buildIndex(br);
            writeIndex(outFile, idx);
        }
    }
}
