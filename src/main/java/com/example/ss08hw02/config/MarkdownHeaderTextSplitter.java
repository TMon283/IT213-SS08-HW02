package com.example.ss08hw02.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.ai.transformer.splitter.TextSplitter;

/**
 * Splits markdown at ATX headers ({@code #} through {@code ######}). Each
 * emitted section is prefixed with its full header path so that an article does
 * not lose its chapter context after it becomes an independent Document.
 */
public final class MarkdownHeaderTextSplitter extends TextSplitter {

    private static final Pattern HEADER = Pattern.compile("^(#{1,6})[ \\t]+(.+?)\\s*$");

    @Override
    protected List<String> splitText(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();
        List<String> currentSection = new ArrayList<>();
        String[] headerPath = new String[6];
        boolean sectionHasBody = false;
        boolean inFence = false;
        char fenceCharacter = 0;

        for (String line : text.split("\\R", -1)) {
            String stripped = line.stripLeading();
            if (isFence(stripped)) {
                char currentFenceCharacter = stripped.charAt(0);
                if (!inFence) {
                    inFence = true;
                    fenceCharacter = currentFenceCharacter;
                }
                else if (currentFenceCharacter == fenceCharacter) {
                    inFence = false;
                }
                currentSection.add(line);
                sectionHasBody = true;
                continue;
            }

            Matcher matcher = inFence ? null : HEADER.matcher(line);
            if (matcher != null && matcher.matches()) {
                if (sectionHasBody || isPreamble(currentSection, headerPath)) {
                    addChunk(chunks, currentSection);
                }

                int level = matcher.group(1).length();
                headerPath[level - 1] = line.stripTrailing();
                Arrays.fill(headerPath, level, headerPath.length, null);

                currentSection = new ArrayList<>();
                for (String header : headerPath) {
                    if (header != null) {
                        currentSection.add(header);
                    }
                }
                sectionHasBody = false;
            }
            else {
                currentSection.add(line);
                sectionHasBody |= !line.isBlank();
            }
        }

        addChunk(chunks, currentSection);
        return chunks;
    }

    private static boolean isFence(String line) {
        return line.startsWith("```") || line.startsWith("~~~");
    }

    private static boolean isPreamble(List<String> lines, String[] headerPath) {
        return Arrays.stream(headerPath).allMatch(header -> header == null)
                && lines.stream().anyMatch(line -> !line.isBlank());
    }

    private static void addChunk(List<String> chunks, List<String> lines) {
        String chunk = String.join("\n", lines).trim();
        if (!chunk.isBlank()) {
            chunks.add(chunk);
        }
    }
}
