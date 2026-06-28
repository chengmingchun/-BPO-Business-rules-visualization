package com.bpo.brv.domain.config;

import java.util.Map;

public interface ConfigClassificationRule {
    boolean supports(Map<String, String> rawBlock);

    String classify(Map<String, String> rawBlock);
}
