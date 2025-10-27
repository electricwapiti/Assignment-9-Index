package org.example;

import java.io.IOException;
import java.nio.file.Path;

public class App {
    public static void main(String[] args) {
    // If a filename is provided use it; otherwise default to the bundled
    // text `Romeo&JulietAct1` at repo root.
    Path input = null;
    if (args != null && args.length > 0) {
      input = Path.of(args[0]);
    } else {
      input = Path.of("Romeo&JulietAct1");
    }

    Path output = Path.of(input.toString() + ".index");
    try {
      InvertedIndex.createIndexFile(input, output);
      System.out.println("Wrote index to: " + output.toAbsolutePath());
    } catch (IOException e) {
      System.err.println("Failed to build index: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
    }
    }
}
