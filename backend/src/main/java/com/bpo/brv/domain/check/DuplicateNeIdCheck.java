package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DuplicateNeIdCheck implements ConfigCheck {
    @Override
    public String code() {
        return "DUPLICATE_NE_ID";
    }

    @Override
    public List<ConfigIssue> inspect(List<ParsedNetworkElement> elements) {
        Map<String, Integer> firstSeenLine = new HashMap<>();
        List<ConfigIssue> issues = new ArrayList<>();
        for (ParsedNetworkElement element : elements) {
            if (element.neId() == null || element.neId().isBlank()) {
                continue;
            }
            Integer previousLine = firstSeenLine.putIfAbsent(element.neId(), element.lineNumber());
            if (previousLine != null) {
                issues.add(new ConfigIssue(code(), IssueSeverity.ERROR, element.neId(), element.lineNumber(), "neId",
                        "网元ID重复，首次出现行: " + previousLine));
            }
        }
        return issues;
    }
}
