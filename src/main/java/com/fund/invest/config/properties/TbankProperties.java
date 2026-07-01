package com.fund.invest.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "invest")
public record TbankProperties(String token) {}
