package com.fund.invest.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "parser")
public record SmartLabProperties(String url, Integer timeout, String agent) {
}