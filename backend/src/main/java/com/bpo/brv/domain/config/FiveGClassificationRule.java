package com.bpo.brv.domain.config;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

@Order(0)
@Component
public class FiveGClassificationRule implements ConfigClassificationRule {
    @Override
    public boolean supports(Map<String, String> rawBlock) {
        return "gNodeB".equalsIgnoreCase(rawBlock.get("elementType"));
    }

    @Override
    public String classify(Map<String, String> rawBlock) {
        return "5G-" + rawBlock.getOrDefault("vendor", "unknown");
    }
}
