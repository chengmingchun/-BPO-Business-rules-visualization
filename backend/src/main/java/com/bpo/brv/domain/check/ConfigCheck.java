package com.bpo.brv.domain.check;

import com.bpo.brv.domain.config.ParsedNetworkElement;

import java.util.List;

public interface ConfigCheck {
    String code();

    List<ConfigIssue> inspect(List<ParsedNetworkElement> elements);
}
