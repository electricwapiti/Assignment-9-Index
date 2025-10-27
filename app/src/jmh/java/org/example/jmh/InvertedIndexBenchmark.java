package org.example.jmh;

import org.example.InvertedIndex;
import org.openjdk.jmh.annotations.*;

import java.io.IOException;
import java.io.StringReader;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Fork(value = 1)
@Warmup(iterations = 1)
@Measurement(iterations = 3)
public class InvertedIndexBenchmark {

    @Param({"1000","5000","20000","100000"})
    public int wordCount;

    private String text;

    private static final String[] DICT = new String[] {
            "the","quick","brown","fox","jumps","over","lazy","dog",
            "lorem","ipsum","dolor","sit","amet","consectetur","adipiscing","elit",
            "apple","orange","banana","grape","music","house","cat","rat"
    };

    @Setup(Level.Trial)
    public void setup() {
        // Generate a text containing wordCount tokens separated by spaces and some punctuation
        StringBuilder sb = new StringBuilder(wordCount * 6);
        Random rnd = new Random(12345);
        for (int i = 0; i < wordCount; i++) {
            if (i > 0) sb.append(' ');
            // Insert some punctuation occasionally
            String w = DICT[rnd.nextInt(DICT.length)];
            if (rnd.nextDouble() < 0.02) {
                // hyphenate sometimes
                w = w + "-" + DICT[rnd.nextInt(DICT.length)];
            }
            sb.append(w);
            if (rnd.nextDouble() < 0.01) sb.append('.');
        }
        this.text = sb.toString();
    }

    @Benchmark
    public void indexText() throws IOException {
        // Use a StringReader to avoid file I/O variability; benchmark core algorithm
        try (StringReader sr = new StringReader(text)) {
            InvertedIndex.buildIndex(sr);
        }
    }
}
