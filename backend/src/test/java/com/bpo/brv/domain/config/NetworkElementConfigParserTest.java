package com.bpo.brv.domain.config;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NetworkElementConfigParserTest {
    @Test
    void parsesBlocksAndClassifiesFiveGElements() throws Exception {
        NetworkElementConfigParser parser = new NetworkElementConfigParser(List.of(
                new FiveGClassificationRule(),
                new DefaultClassificationRule()
        ));

        List<ParsedNetworkElement> elements = parser.parse(new StringReader("""
                [NE]
                neId=NE-001
                vendor=Huawei
                region=North
                elementType=gNodeB
                dacTable=DAC_CDR_5G
                counters=traffic,latency
                threshold.traffic.min=0
                threshold.traffic.max=100
                threshold.latency.min=0
                threshold.latency.max=80
                """));

        assertThat(elements).hasSize(1);
        assertThat(elements.getFirst().category()).isEqualTo("5G-Huawei");
        assertThat(elements.getFirst().counters()).containsExactly("traffic", "latency");
        assertThat(elements.getFirst().thresholds().get("traffic").isValidRange()).isTrue();
    }
}
