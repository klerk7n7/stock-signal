package com.fund.invest.api;

import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tinkoff.piapi.contract.v1.Share;
import ru.tinkoff.piapi.core.InvestApi;

import java.util.List;

@Component
public class InstrumentsClient {

    @Autowired
    private final InvestApi tbankApi;

    public InstrumentsClient(InvestApi tbankApi) {
        this.tbankApi = tbankApi;
    }

    @SneakyThrows
    public List<Share> getAllShares() {
        List<Share> allShares = tbankApi.getInstrumentsService().getAllSharesSync();
        return allShares
                .stream()
                .filter(share -> share.getBuyAvailableFlag() && share.getSellAvailableFlag())
                .toList();
    }

}
