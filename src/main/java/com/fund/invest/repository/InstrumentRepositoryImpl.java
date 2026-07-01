package com.fund.invest.repository;

import com.fund.invest.domain.model.Instrument;
import db.tables.records.InstrumentsRecord;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.jooq.SelectField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static db.tables.Instruments.INSTRUMENTS;


@Repository
public class InstrumentRepositoryImpl implements InstrumentRepository {

    @Autowired
    private DSLContext dsl;

    private static final SelectField<?>[] INSTRUMENT_FIELDS = {
            INSTRUMENTS.FIGI,
            INSTRUMENTS.TICKER,
            INSTRUMENTS.NAME,
            INSTRUMENTS.SECTOR,
            INSTRUMENTS.CURRENCY,
            INSTRUMENTS.EXCHANGE,
            INSTRUMENTS.IPO_DATE,
            INSTRUMENTS.COUNTRY_OF_RISK,
            INSTRUMENTS.SHARE_TYPE,
            INSTRUMENTS.DIV_YIELD_FLAG,
            INSTRUMENTS.FOR_QUAL_INVESTOR_FLAG
    };

    @Override
    public Optional<Instrument> findByTicker(String ticker) {
        return dsl.select(INSTRUMENT_FIELDS)
                .from(INSTRUMENTS)
                .where(INSTRUMENTS.TICKER.eq(ticker))
                .limit(1)
                .fetchOptional()
                .map(record -> record.into(Instrument.class));
    }

    @Override
    public List<Instrument> findBySector(String sector) {
        return dsl.select(INSTRUMENT_FIELDS)
                .from(INSTRUMENTS)
                .where(INSTRUMENTS.SECTOR.eq(sector))
                .and(INSTRUMENTS.COUNTRY_OF_RISK.eq("RU"))
                .and(INSTRUMENTS.CLASS_CODE.eq("TQBR"))
                .and(INSTRUMENTS.SHARE_TYPE.notEqual("SHARE_TYPE_PREFERRED"))
                .fetchInto(Instrument.class);
    }

    @Override
    public Optional<String> findSectorByTicker(String ticker) {
        return dsl.select(INSTRUMENTS.SECTOR)
                .from(INSTRUMENTS)
                .where(INSTRUMENTS.TICKER.eq(ticker))
                .limit(1)
                .fetchOptional(INSTRUMENTS.SECTOR);
    }

    @Override
    public void save(InstrumentsRecord instrumentsRecord) {
        dsl.insertInto(INSTRUMENTS)
                .set(INSTRUMENTS.FIGI, instrumentsRecord.getFigi())
                .set(INSTRUMENTS.TICKER, instrumentsRecord.getTicker())
                .set(INSTRUMENTS.CLASS_CODE, instrumentsRecord.getClassCode())
                .set(INSTRUMENTS.ISIN, instrumentsRecord.getIsin())
                .set(INSTRUMENTS.LOT, instrumentsRecord.getLot())
                .set(INSTRUMENTS.CURRENCY, instrumentsRecord.getCurrency())
                .set(INSTRUMENTS.EXCHANGE, instrumentsRecord.getExchange())
                .set(INSTRUMENTS.NAME, instrumentsRecord.getName())
                .set(INSTRUMENTS.IPO_DATE, instrumentsRecord.getIpoDate())
                .set(INSTRUMENTS.ISSUE_SIZE, instrumentsRecord.getIssueSize())
                .set(INSTRUMENTS.COUNTRY_OF_RISK, instrumentsRecord.getCountryOfRisk())
                .set(INSTRUMENTS.SECTOR, instrumentsRecord.getSector())
                .set(INSTRUMENTS.SHARE_TYPE, instrumentsRecord.getShareType())
                .set(INSTRUMENTS.TRADING_STATUS, instrumentsRecord.getTradingStatus())
                .set(INSTRUMENTS.DIV_YIELD_FLAG, instrumentsRecord.getDivYieldFlag())
                .set(INSTRUMENTS.FOR_QUAL_INVESTOR_FLAG, instrumentsRecord.getForQualInvestorFlag())
                .execute();
    }

    @Override
    public void saveAll(List<InstrumentsRecord> instrumentsRecords) {
        List<Query> queries = new ArrayList<>();
        for (InstrumentsRecord record : instrumentsRecords) {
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
    public boolean existsByTicker(String ticker) {
        return dsl.selectCount()
                .from(INSTRUMENTS)
                .where(INSTRUMENTS.TICKER.eq(ticker))
                .fetchOne(0, Integer.class) > 0;
    }
}