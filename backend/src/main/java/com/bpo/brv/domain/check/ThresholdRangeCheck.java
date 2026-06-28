package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import com.bpo.brv.domain.config.Threshold;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ThresholdRangeCheck implements ConfigCheck {
    @Override
    public String code() {
        return "THRESHOLD_RANGE";
    }

    @Override
    public List<ConfigIssue> inspect(List<ParsedNetworkElement> elements) {
        List<ConfigIssue> issues = new ArrayList<>();
        for (ParsedNetworkElement element : elements) {
            for (Map.Entry<String, Threshold> entry : element.thresholds().entrySet()) {
                Threshold threshold = entry.getValue();
                if (threshold.min() == null || threshold.max() == null) {
                    issues.add(new ConfigIssue(code(), IssueSeverity.WARN, element.neId(), element.lineNumber(),
                            "threshold." + entry.getKey(), "阈值上下限未配置完整"));
                } else if (!threshold.isValidRange()) {
                    issues.add(new ConfigIssue(code(), IssueSeverity.ERROR, element.neId(), element.lineNumber(),
                            "threshold." + entry.getKey(), "阈值下限不能大于上限"));
                }
            }
        }
        return issues;
    }
}
