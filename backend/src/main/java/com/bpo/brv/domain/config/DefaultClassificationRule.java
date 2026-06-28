package com.bpo.brv.domain.config;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DefaultClassificationRule implements ConfigClassificationRule {
    @Override
    public boolean supports(Map<String, String> rawBlock) {
        return true;
    }

    @Override
    public String classify(Map<String, String> rawBlock) {
        String vendor = rawBlock.getOrDefault("vendor", "unknown");
        String elementType = rawBlock.getOrDefault("elementType", "unknown");
        return vendor + "-" + elementType;
    }
}
