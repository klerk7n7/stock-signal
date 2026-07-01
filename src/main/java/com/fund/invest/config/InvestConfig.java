package com.fund.invest.config;

import com.fund.invest.config.properties.TbankProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.tinkoff.piapi.core.InvestApi;

@Configuration
public class InvestConfig {

    @Bean
    public InvestApi tbankApi(TbankProperties tbankProperties){
        return InvestApi.create(tbankProperties.token());
    }

}
