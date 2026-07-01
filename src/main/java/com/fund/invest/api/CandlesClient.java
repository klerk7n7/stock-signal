package com.fund.invest.api;

import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tinkoff.piapi.contract.v1.CandleInterval;
import ru.tinkoff.piapi.contract.v1.HistoricCandle;
import ru.tinkoff.piapi.core.InvestApi;

import java.time.Instant;
import java.util.List;

@Component
public class CandlesClient {

    @Autowired
    private final InvestApi tbankApi;

    public CandlesClient(InvestApi tbankApi) {
        this.tbankApi = tbankApi;
    }

    @SneakyThrows
    public String getInstrumentByTicker(String ticker) {
        return tbankApi.getInstrumentsService()
                .findInstrumentSync(ticker)
                .stream()
                .filter(instrument -> instrument.getClassCode().equals("TQBR"))
                .findFirst()
                .get()
                .getFigi();
    }

    @SneakyThrows
    public List<HistoricCandle> getCandlesByFigiTradeDates(String instrumentFigi, Instant fromDate, Instant toDate) {
        return tbankApi.getMarketDataService()
                .getCandlesSync(
                        instrumentFigi,
                        fromDate,
                        toDate,
                        CandleInterval.CANDLE_INTERVAL_DAY
                );
    }
}
