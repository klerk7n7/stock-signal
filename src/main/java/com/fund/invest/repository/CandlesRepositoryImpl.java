package com.fund.invest.repository;

import db.Tables;
import db.tables.records.CandlesRecord;
import db.tables.records.InstrumentsRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

import static db.tables.Candles.CANDLES;
import static db.tables.Instruments.INSTRUMENTS;
import static org.jooq.impl.DSL.percentileCont;


@Repository
@RequiredArgsConstructor
public class CandlesRepositoryImpl implements CandleRepository {

    @Autowired
    private DSLContext dsl;

    @Override
    public void insertInstruments(List<InstrumentsRecord> historyRecords) {
        List<Query> queries = new ArrayList<>();
        for (InstrumentsRecord record : historyRecords) {
            queries.add(
                    dsl.insertInto(INSTRUMENTS)
                            .set(INSTRUMENTS.FIGI, record.getFigi())
                            .set(INSTRUMENTS.TICKER, record.getTicker())
                            .set(INSTRUMENTS.CLASS_CODE, record.getClassCode())
                            .set(INSTRUMENTS.ISIN, record.getIsin())
                            .set(INSTRUMENTS.LOT, record.getLot())
                            .set(INSTRUMENTS.CURRENCY, record.getCurrency())
                            .set(INSTRUMENTS.EXCHANGE, record.getExchange())
                            .set(INSTRUMENTS.NAME, record.getName())
                            .set(INSTRUMENTS.IPO_DATE, record.getIpoDate())
                            .set(INSTRUMENTS.ISSUE_SIZE, record.getIssueSize())
                            .set(INSTRUMENTS.COUNTRY_OF_RISK, record.getCountryOfRisk())
                            .set(INSTRUMENTS.SECTOR, record.getSector())
                            .set(INSTRUMENTS.SHARE_TYPE, record.getShareType())
                            .set(INSTRUMENTS.TRADING_STATUS, record.getTradingStatus())
                            .set(INSTRUMENTS.DIV_YIELD_FLAG, record.getDivYieldFlag())
                            .set(INSTRUMENTS.FOR_QUAL_INVESTOR_FLAG, record.getForQualInvestorFlag())
            );
        }
        dsl.batch(queries).execute();
    }

    @Override
    public Integer insertCandles(CandlesRecord candleRecord) {
        CandlesRecord inserted = dsl.insertInto(CANDLES)
                .set(CANDLES.FIGI, candleRecord.getFigi())
                .set(CANDLES.INTERVAL, candleRecord.getInterval())
                .set(CANDLES.TRADE_DATE, candleRecord.getTradeDate())
                .set(CANDLES.OPEN_PRICE, candleRecord.getOpenPrice())
                .set(CANDLES.CLOSE_PRICE, candleRecord.getClosePrice())
                .set(CANDLES.HIGH_PRICE, candleRecord.getHighPrice())
                .set(CANDLES.LOW_PRICE, candleRecord.getLowPrice())
                .set(CANDLES.VOLUME, candleRecord.getVolume())
                .returning(CANDLES.ID)
                .fetchOne();
        return inserted != null ? inserted.getId() : null;
    }

    @Override
    public CandlesRecord getCandleById(Integer id) {
        return dsl.select(Tables.CANDLES.CLOSE_PRICE)
                .from(Tables.CANDLES)
                .where(Tables.CANDLES.ID.eq(id))
                .fetchOneInto(CandlesRecord.class);
    }
}
