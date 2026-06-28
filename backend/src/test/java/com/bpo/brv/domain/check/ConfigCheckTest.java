package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import com.bpo.brv.domain.config.Threshold;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ConfigCheckTest {
    @Test
    void detectsUnsupportedCounterAndInvalidThreshold() {
        ParsedNetworkElement element = new ParsedNetworkElement(
                "NE-001",
                "Huawei",
                "North",
                "gNodeB",
                "DAC_CDR_5G",
                List.of("unknown_counter"),
                Map.of("unknown_counter", new Threshold(new BigDecimal("3"), new BigDecimal("1"))),
                Map.of(),
                7,
                "5G-Huawei"
        );

        List<ConfigIssue> counterIssues = new SupportedCounterCheck().inspect(List.of(element));
        List<ConfigIssue> thresholdIssues = new ThresholdRangeCheck().inspect(List.of(element));

        assertThat(counterIssues).extracting(ConfigIssue::checkCode).containsExactly("SUPPORTED_COUNTER");
        assertThat(thresholdIssues).extracting(ConfigIssue::checkCode).containsExactly("THRESHOLD_RANGE");
    }
}
