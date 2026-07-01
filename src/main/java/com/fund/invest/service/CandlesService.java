package com.fund.invest.service;

import com.fund.invest.api.CandlesClient;
import com.fund.invest.mapper.CandlesRecordMapper;
import com.fund.invest.repository.CandlesRepositoryImpl;
import db.tables.records.CandlesRecord;
import org.mapstruct.factory.Mappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tinkoff.piapi.contract.v1.HistoricCandle;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
public class CandlesService {

    @Autowired
    private final CandlesRepositoryImpl candlesRepositoryImpl;

    @Autowired
    private final CandlesClient candlesClient;

    private static final Logger log = LoggerFactory.getLogger(CandlesService.class);
    private static final CandlesRecordMapper candlesRecordMapper = Mappers.getMapper(CandlesRecordMapper.class);

    public CandlesService(CandlesRepositoryImpl candlesRepositoryImpl, CandlesClient candlesClient) {
        this.candlesRepositoryImpl = candlesRepositoryImpl;
        this.candlesClient = candlesClient;
    }

    public Optional<Integer> saveCandles(String ticket, LocalDate fromDate, LocalDate toDate) {
        String instrumentFigi = candlesClient.getInstrumentByTicker(ticket);
        Instant fromInstant = fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant toInstant = toDate.atStartOfDay(ZoneId.systemDefault()).toInstant();

        List<HistoricCandle> candles = candlesClient.getCandlesByFigiTradeDates(instrumentFigi, fromInstant, toInstant);
        List<CandlesRecord> candlesRecord = candles
                .stream()
                .map(candle -> candlesRecordMapper.mapToRecord(candle, instrumentFigi, "1d"))
                .toList();

        for (CandlesRecord candleRecord : candlesRecord) {
            try {
                return Optional.ofNullable(candlesRepositoryImpl.insertCandles(candleRecord));
            } catch (Exception ex) {
                log.info(String.format(
                                "Duplicate candle data violation: FIGI '%s' for date %s already exists in database. %s",
                                candlesRecord.get(0).getFigi(),
                                candlesRecord.get(0).getTradeDate(),
                                "Please verify candle data or use update operation instead."
                        )
                );
            }
        }
        return Optional.empty();
    }

    public Optional<CandlesRecord> getCandleById(Integer idCandle) {
        return Optional.ofNullable(candlesRepositoryImpl.getCandleById(idCandle));
    }
}
