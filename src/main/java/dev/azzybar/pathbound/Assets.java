// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound;

// Classes related to the static helpers
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public final class Assets {
    private Assets() {}

    // Equivalent to getResource(), returns a url
    public static URL url(String path) {
        return Objects.requireNonNull(Assets.class.getResource(path), "Resource URL cannot be null");
    }

    // Equivalent to getResourceAsStream(), returns an input stream
    public static InputStream stream(String path) {
        return Objects.requireNonNull(Assets.class.getResourceAsStream(path), "Resource Stream cannot be null");
    }

    // Reads primarily manifest and data files, using UTF-8 encoding
    public static List<String> readLines(String path) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream(path), StandardCharsets.UTF_8))) {
            return br.lines()
                     .map(String::strip)
                     .filter(line -> !line.isEmpty())
                     .toList();
        }
    }
}
