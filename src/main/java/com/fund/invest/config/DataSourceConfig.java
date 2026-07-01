package com.fund.invest.config;

import com.fund.invest.config.properties.DataSourceProperties;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    public DataSource dataSource(DataSourceProperties dataSourceProperties) {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(dataSourceProperties.url());
        dataSource.setUser(dataSourceProperties.username());
        dataSource.setPassword(dataSourceProperties.password());
        return dataSource;
    }
}