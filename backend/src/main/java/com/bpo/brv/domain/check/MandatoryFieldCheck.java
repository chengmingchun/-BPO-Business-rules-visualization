package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MandatoryFieldCheck implements ConfigCheck {
    @Override
    public String code() {
        return "MANDATORY_FIELD";
    }

    @Override
    public List<ConfigIssue> inspect(List<ParsedNetworkElement> elements) {
        List<ConfigIssue> issues = new ArrayList<>();
        for (ParsedNetworkElement element : elements) {
            require(issues, element, "neId", element.neId());
            require(issues, element, "vendor", element.vendor());
            require(issues, element, "elementType", element.elementType());
            require(issues, element, "counters", String.join(",", element.counters()));
        }
        return issues;
    }

    private void require(List<ConfigIssue> issues, ParsedNetworkElement element, String field, String value) {
        if (value == null || value.isBlank()) {
            issues.add(new ConfigIssue(code(), IssueSeverity.ERROR, element.neId(), element.lineNumber(), field, "必填字段缺失: " + field));
        }
    }
}
