package com.bpo.brv.infrastructure.dac;

import com.bpo.brv.domain.config.ParsedNetworkElement;

import java.util.List;

public interface DacCdrGateway {
    List<DacCdr> findCdrs(ParsedNetworkElement element);
}
