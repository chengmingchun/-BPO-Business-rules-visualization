package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class DacBindingCheck implements ConfigCheck {
    private static final Map<String, String> REQUIRED_TABLE_BY_ELEMENT_TYPE = Map.of(
            "gNodeB", "DAC_CDR_5G",
            "eNodeB", "DAC_CDR_4G"
    );

    @Override
    public String code() {
        return "DAC_BINDING";
    }

    @Override
    public List<ConfigIssue> inspect(List<ParsedNetworkElement> elements) {
        List<ConfigIssue> issues = new ArrayList<>();
        for (ParsedNetworkElement element : elements) {
            String requiredTable = REQUIRED_TABLE_BY_ELEMENT_TYPE.get(element.elementType());
            if (element.dacTable() == null || element.dacTable().isBlank()) {
                issues.add(new ConfigIssue(code(), IssueSeverity.ERROR, element.neId(), element.lineNumber(), "dacTable",
                        "缺少DAC二方件话单表绑定"));
            } else if (requiredTable != null && !requiredTable.equalsIgnoreCase(element.dacTable())) {
                issues.add(new ConfigIssue(code(), IssueSeverity.ERROR, element.neId(), element.lineNumber(), "dacTable",
                        "网元类型 " + element.elementType() + " 应绑定 " + requiredTable));
            }
        }
        return issues;
    }
}
