package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class SupportedCounterCheck implements ConfigCheck {
    private static final Set<String> SUPPORTED_COUNTERS = Set.of("traffic", "drop_rate", "latency");

    @Override
    public String code() {
        return "SUPPORTED_COUNTER";
    }

    @Override
    public List<ConfigIssue> inspect(List<ParsedNetworkElement> elements) {
        List<ConfigIssue> issues = new ArrayList<>();
        for (ParsedNetworkElement element : elements) {
            for (String counter : element.counters()) {
                if (!SUPPORTED_COUNTERS.contains(counter)) {
                    issues.add(new ConfigIssue(code(), IssueSeverity.ERROR, element.neId(), element.lineNumber(), "counters",
                            "不支持的指标: " + counter));
                }
            }
        }
        return issues;
    }
}
