package org.example;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class InvertedIndexTest {

    @Test
    void buildsIndexAndWritesFile() throws IOException {
        String sample = "The brown cat and the blue rat live in the brown house. They enjoy live music concerts.";

        Path temp = Files.createTempFile("sample", ".txt");
        Files.writeString(temp, sample, StandardCharsets.UTF_8);

        Path out = Files.createTempFile("sample", ".index");
        // run
        InvertedIndex.createIndexFile(temp, out);

        String content;
        try (BufferedReader br = Files.newBufferedReader(out, StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            content = sb.toString();
        }

        // Basic checks: keys exist and postings contain expected positions
        assertTrue(content.contains("\"brown\": [1, 10]"));
        assertTrue(content.contains("\"blue\": [5]"));
        assertTrue(content.contains("\"cat\": [2]"));
        assertTrue(content.contains("\"concerts\": [16]"));
    }
}
