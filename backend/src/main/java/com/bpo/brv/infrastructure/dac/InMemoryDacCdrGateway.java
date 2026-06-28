package com.bpo.brv.infrastructure.dac;

import com.bpo.brv.domain.config.ParsedNetworkElement;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class InMemoryDacCdrGateway implements DacCdrGateway {
    private final List<DacCdr> rows = List.of(
            row("NE-BJ-001", "DAC_CDR_5G", 1, "traffic", "3890", "drop_rate", "1.2", "latency", "32"),
            row("NE-BJ-001", "DAC_CDR_5G", 2, "traffic", "4180", "drop_rate", "1.4", "latency", "35"),
            row("NE-SH-002", "DAC_CDR_4G", 1, "traffic", "1880", "drop_rate", "2.1", "latency", "48"),
            row("NE-SH-002", "DAC_CDR_4G", 2, "traffic", "2030", "drop_rate", "1.9", "latency", "43"),
            row("NE-GZ-003", "DAC_CDR_5G", 1, "traffic", "3210", "drop_rate", "0.9", "latency", "29")
    );

    @Override
    public List<DacCdr> findCdrs(ParsedNetworkElement element) {
        return rows.stream()
                .filter(row -> row.neId().equals(element.neId()))
                .filter(row -> row.sourceTable().equalsIgnoreCase(element.dacTable()))
                .toList();
    }

    private DacCdr row(String neId, String table, int hourOffset, String k1, String v1, String k2, String v2, String k3, String v3) {
        return new DacCdr(neId, table, LocalDateTime.now().minusHours(4L - hourOffset),
                Map.of(k1, new BigDecimal(v1), k2, new BigDecimal(v2), k3, new BigDecimal(v3)));
    }
}
