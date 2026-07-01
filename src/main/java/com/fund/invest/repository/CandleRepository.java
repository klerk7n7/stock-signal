package com.fund.invest.repository;

import db.tables.records.CandlesRecord;
import db.tables.records.InstrumentsRecord;

import java.util.List;

public interface CandleRepository {
    void insertInstruments(List<InstrumentsRecord> historyRecords);

    Integer insertCandles(CandlesRecord candleRecord);

    CandlesRecord getCandleById(Integer id);
}
