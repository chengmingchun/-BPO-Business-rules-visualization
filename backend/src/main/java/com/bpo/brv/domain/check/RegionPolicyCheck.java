package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class RegionPolicyCheck implements ConfigCheck {
    private static final Set<String> ALLOWED_REGIONS = Set.of("North", "East", "South", "West", "Central");

    @Override
    public String code() {
        return "REGION_POLICY";
    }

    @Override
    public List<ConfigIssue> inspect(List<ParsedNetworkElement> elements) {
        List<ConfigIssue> issues = new ArrayList<>();
        for (ParsedNetworkElement element : elements) {
            if (element.region() == null || element.region().isBlank()) {
                issues.add(new ConfigIssue(code(), IssueSeverity.WARN, element.neId(), element.lineNumber(), "region", "区域未配置"));
            } else if (!ALLOWED_REGIONS.contains(element.region())) {
                issues.add(new ConfigIssue(code(), IssueSeverity.ERROR, element.neId(), element.lineNumber(), "region", "区域不在准入枚举内"));
            }
        }
        return issues;
    }
}
