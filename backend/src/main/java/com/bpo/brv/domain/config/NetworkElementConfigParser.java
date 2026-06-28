package com.bpo.brv.domain.config;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class NetworkElementConfigParser {
    private final List<ConfigClassificationRule> classificationRules;

    public NetworkElementConfigParser(List<ConfigClassificationRule> classificationRules) {
        this.classificationRules = classificationRules;
    }

    public List<ParsedNetworkElement> parse(Reader reader) throws IOException {
        List<Block> blocks = splitBlocks(reader);
        List<ParsedNetworkElement> elements = new ArrayList<>();
        for (Block block : blocks) {
            Map<String, String> raw = block.values();
            List<String> counters = splitCsv(raw.get("counters"));
            Map<String, Threshold> thresholds = parseThresholds(raw, counters);
            String category = classificationRules.stream()
                    .filter(rule -> rule.supports(raw))
                    .findFirst()
                    .map(rule -> rule.classify(raw))
                    .orElse("unknown");
            elements.add(new ParsedNetworkElement(
                    raw.get("neId"),
                    raw.get("vendor"),
                    raw.get("region"),
                    raw.get("elementType"),
                    raw.get("dacTable"),
                    counters,
                    thresholds,
                    Map.copyOf(raw),
                    block.lineNumber(),
                    category
            ));
        }
        return elements;
    }

    private List<Block> splitBlocks(Reader reader) throws IOException {
        List<Block> blocks = new ArrayList<>();
        Map<String, String> current = new LinkedHashMap<>();
        int blockStart = 1;
        int lineNumber = 0;

        try (BufferedReader bufferedReader = new BufferedReader(reader)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isBlank() || trimmed.startsWith("#")) {
                    continue;
                }
                if ("[NE]".equalsIgnoreCase(trimmed)) {
                    if (!current.isEmpty()) {
                        blocks.add(new Block(blockStart, new LinkedHashMap<>(current)));
                        current.clear();
                    }
                    blockStart = lineNumber;
                    continue;
                }
                int separator = trimmed.indexOf('=');
                if (separator > 0) {
                    current.put(trimmed.substring(0, separator).trim(), trimmed.substring(separator + 1).trim());
                }
            }
        }

        if (!current.isEmpty()) {
            blocks.add(new Block(blockStart, current));
        }
        return blocks;
    }

    private List<String> splitCsv(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        String[] parts = value.split(",");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isBlank()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    private Map<String, Threshold> parseThresholds(Map<String, String> raw, List<String> counters) {
        Map<String, Threshold> thresholds = new LinkedHashMap<>();
        for (String counter : counters) {
            BigDecimal min = decimal(raw.get("threshold." + counter + ".min"));
            BigDecimal max = decimal(raw.get("threshold." + counter + ".max"));
            thresholds.put(counter, new Threshold(min, max));
        }
        return thresholds;
    }

    private BigDecimal decimal(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return new BigDecimal(value);
    }

    private record Block(int lineNumber, Map<String, String> values) {
    }
}
