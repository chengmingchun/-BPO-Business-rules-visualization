package com.bpo.brv.domain.check;

public record ConfigIssue(
        String checkCode,
        IssueSeverity severity,
        String neId,
        int lineNumber,
        String fieldName,
        String message
) {
}
