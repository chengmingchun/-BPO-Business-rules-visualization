package com.bpo.brv.domain.config;

import java.util.List;
import java.util.Map;

public record ParsedNetworkElement(
        String neId,
        String vendor,
        String region,
        String elementType,
        String dacTable,
        List<String> counters,
        Map<String, Threshold> thresholds,
        Map<String, String> raw,
        int lineNumber,
        String category
) {
}
