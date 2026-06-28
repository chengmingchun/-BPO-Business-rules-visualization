package com.bpo.brv.application;

import com.bpo.brv.domain.check.ConfigIssue;

import java.util.List;

public record ImportResult(
        int parsedElements,
        int persistedMetrics,
        List<ConfigIssue> issues
) {
}
