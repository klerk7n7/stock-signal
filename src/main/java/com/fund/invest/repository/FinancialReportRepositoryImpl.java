package com.fund.invest.repository;

import com.fund.invest.domain.model.MediansMultipliers;
import com.fund.invest.domain.model.Multipliers;
import db.tables.records.FinancialReportsRecord;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static db.Tables.CANDLES;
import static db.tables.FinancialReports.FINANCIAL_REPORTS;
import static db.tables.Instruments.INSTRUMENTS;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.percentileCont;

@Repository
public class FinancialReportRepositoryImpl implements FinancialReportRepository {

    private final DSLContext dsl;
    private static final String CLASS_CODE_TQBR = "TQBR";

    public FinancialReportRepositoryImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Optional<MediansMultipliers> findMediansBySectorAndYear(String sector, Integer year) {
        MediansMultipliers mediansMultipliers = dsl.select(
                        INSTRUMENTS.SECTOR,
                        count(FINANCIAL_REPORTS.TICKER).as("count_tickers"),
                        percentileCont(0.5).withinGroupOrderBy(FINANCIAL_REPORTS.PE).as("median_pe"),
                        percentileCont(0.5).withinGroupOrderBy(FINANCIAL_REPORTS.PFCF).as("median_pfcf"),
                        percentileCont(0.5).withinGroupOrderBy(FINANCIAL_REPORTS.PBV).as("median_pbv"),
                        percentileCont(0.5).withinGroupOrderBy(FINANCIAL_REPORTS.EV_EBITDA).as("median_ev_ebitda"),
                        percentileCont(0.5).withinGroupOrderBy(FINANCIAL_REPORTS.DEBT_EBITDA).as("median_debt_ebitda"),
                        percentileCont(0.5).withinGroupOrderBy(FINANCIAL_REPORTS.ROE).as("median_roe"),
                        percentileCont(0.5).withinGroupOrderBy(FINANCIAL_REPORTS.EBITDA_MARGIN).as("median_ebitda_margin")
                )
                .from(FINANCIAL_REPORTS)
                .join(INSTRUMENTS)
                .on(INSTRUMENTS.TICKER.eq(FINANCIAL_REPORTS.TICKER))
                .where(INSTRUMENTS.COUNTRY_OF_RISK.eq("RU"))
                .and(INSTRUMENTS.CLASS_CODE.eq(CLASS_CODE_TQBR))
                .and(INSTRUMENTS.SECTOR.eq(sector))
                .and(FINANCIAL_REPORTS.YEAR.eq(year))
                .groupBy(INSTRUMENTS.SECTOR)
                .fetchOneInto(MediansMultipliers.class);

        return Optional.ofNullable(mediansMultipliers);
    }

    @Override
    public Optional<Multipliers> findMultipliersByTickerAndYear(String ticker, Integer year) {
        Multipliers multipliers = dsl.select(
                        FINANCIAL_REPORTS.TICKER,
                        FINANCIAL_REPORTS.PE.as("pe"),
                        FINANCIAL_REPORTS.PFCF.as("pfcf"),
                        FINANCIAL_REPORTS.PBV.as("pbv"),
                        FINANCIAL_REPORTS.EV_EBITDA.as("ev_ebitda"),
                        FINANCIAL_REPORTS.DEBT_EBITDA.as("debt_ebitda"),
                        FINANCIAL_REPORTS.ROE.as("roe"),
                        FINANCIAL_REPORTS.EBITDA_MARGIN.as("ebitda_margin")
                )
                .from(FINANCIAL_REPORTS)
                .join(INSTRUMENTS)
                .on(INSTRUMENTS.TICKER.eq(FINANCIAL_REPORTS.TICKER))
                .where(INSTRUMENTS.COUNTRY_OF_RISK.eq("RU"))
                .and(INSTRUMENTS.CLASS_CODE.eq(CLASS_CODE_TQBR))
                .and(INSTRUMENTS.TICKER.eq(ticker))
                .and(FINANCIAL_REPORTS.YEAR.eq(year))
                .fetchOneInto(Multipliers.class);

        return Optional.ofNullable(multipliers);
    }

    @Override
    public Optional<BigDecimal> calculateFairPrice(String ticker, Integer year) {
        BigDecimal fairPrice = dsl.select(
                        FINANCIAL_REPORTS.EPS.multiply(FINANCIAL_REPORTS.PE)
                )
                .from(FINANCIAL_REPORTS)
                .where(FINANCIAL_REPORTS.YEAR.eq(year))
                .and(FINANCIAL_REPORTS.TICKER.eq(ticker))
                .fetchOne(FINANCIAL_REPORTS.EPS.multiply(FINANCIAL_REPORTS.PE));

        return Optional.ofNullable(fairPrice);
    }

    @Override
    public Optional<BigDecimal> findClosingPriceByDate(String ticker, LocalDate date) {
        BigDecimal closePrice = dsl.select(CANDLES.CLOSE_PRICE)
                .from(CANDLES)
                .join(INSTRUMENTS)
                .on(CANDLES.FIGI.eq(INSTRUMENTS.FIGI))
                .where(INSTRUMENTS.TICKER.eq(ticker))
                .and(CANDLES.TRADE_DATE.eq(date))
                .orderBy(CANDLES.TRADE_DATE.desc())
                .limit(1)
                .fetchOneInto(BigDecimal.class);

        return Optional.ofNullable(closePrice);
    }

    @Override
    public Integer countCompaniesBySectorAndYear(String sector, Integer year) {
        return dsl.selectCount()
                .from(FINANCIAL_REPORTS)
                .join(INSTRUMENTS).on(INSTRUMENTS.TICKER.eq(FINANCIAL_REPORTS.TICKER))
                .where(INSTRUMENTS.SECTOR.eq(sector))
                .and(FINANCIAL_REPORTS.YEAR.eq(year))
                .and(INSTRUMENTS.CLASS_CODE.eq(CLASS_CODE_TQBR))
                .fetchOptional()
                .map(record -> record.get(0, Integer.class))
                .orElse(0);
    }

    @Override
    public void insertFinancialReport(FinancialReportsRecord financialReportsRecord) {
        dsl.insertInto(FINANCIAL_REPORTS)
                .set(FINANCIAL_REPORTS.TICKER, financialReportsRecord.getTicker())
                .set(FINANCIAL_REPORTS.YEAR, financialReportsRecord.getYear())
                .set(FINANCIAL_REPORTS.REPORT_DATE, financialReportsRecord.getReportDate())
                .set(FINANCIAL_REPORTS.REVENUE, financialReportsRecord.getRevenue())
                .set(FINANCIAL_REPORTS.OPERATING_INCOME, financialReportsRecord.getOperatingIncome())
                .set(FINANCIAL_REPORTS.EBITDA, financialReportsRecord.getEbitda())
                .set(FINANCIAL_REPORTS.NET_INCOME, financialReportsRecord.getNetIncome())
                .set(FINANCIAL_REPORTS.OCF, financialReportsRecord.getOcf())
                .set(FINANCIAL_REPORTS.CAPEX, financialReportsRecord.getCapex())
                .set(FINANCIAL_REPORTS.FCF, financialReportsRecord.getFcf())
                .set(FINANCIAL_REPORTS.DIV_YIELD, financialReportsRecord.getDivYield())
                .set(FINANCIAL_REPORTS.DIV_PAYOUT_RATIO, financialReportsRecord.getDivPayoutRatio())
                .set(FINANCIAL_REPORTS.OPEX, financialReportsRecord.getOpex())
                .set(FINANCIAL_REPORTS.AMORTIZATION, financialReportsRecord.getAmortization())
                .set(FINANCIAL_REPORTS.EMPLOYMENT_EXPENSES, financialReportsRecord.getEmploymentExpenses())
                .set(FINANCIAL_REPORTS.ASSETS, financialReportsRecord.getAssets())
                .set(FINANCIAL_REPORTS.NET_ASSETS, financialReportsRecord.getNetAssets())
                .set(FINANCIAL_REPORTS.DEBT, financialReportsRecord.getDebt())
                .set(FINANCIAL_REPORTS.CASH, financialReportsRecord.getCash())
                .set(FINANCIAL_REPORTS.NET_DEBT, financialReportsRecord.getNetDebt())
                .set(FINANCIAL_REPORTS.COMMON_SHARE, financialReportsRecord.getCommonShare())
                .set(FINANCIAL_REPORTS.NUMBER_OF_SHARES, financialReportsRecord.getNumberOfShares())
                .set(FINANCIAL_REPORTS.FREE_FLOAT, financialReportsRecord.getFreeFloat())
                .set(FINANCIAL_REPORTS.MARKET_CAP, financialReportsRecord.getMarketCap())
                .set(FINANCIAL_REPORTS.EV, financialReportsRecord.getEv())
                .set(FINANCIAL_REPORTS.BOOK_VALUE, financialReportsRecord.getBookValue())
                .set(FINANCIAL_REPORTS.EPS, financialReportsRecord.getEps())
                .set(FINANCIAL_REPORTS.FCF_SHARE, financialReportsRecord.getFcfShare())
                .set(FINANCIAL_REPORTS.BV_SHARE, financialReportsRecord.getBvShare())
                .set(FINANCIAL_REPORTS.EBITDA_MARGIN, financialReportsRecord.getEbitdaMargin())
                .set(FINANCIAL_REPORTS.NET_MARGIN, financialReportsRecord.getNetMargin())
                .set(FINANCIAL_REPORTS.FCF_YIELD, financialReportsRecord.getFcfYield())
                .set(FINANCIAL_REPORTS.ROE, financialReportsRecord.getRoe())
                .set(FINANCIAL_REPORTS.ROA, financialReportsRecord.getRoa())
                .set(FINANCIAL_REPORTS.PE, financialReportsRecord.getPe())
                .set(FINANCIAL_REPORTS.PFCF, financialReportsRecord.getPfcf())
                .set(FINANCIAL_REPORTS.PS, financialReportsRecord.getPs())
                .set(FINANCIAL_REPORTS.PBV, financialReportsRecord.getPbv())
                .set(FINANCIAL_REPORTS.EV_EBITDA, financialReportsRecord.getEvEbitda())
                .set(FINANCIAL_REPORTS.DEBT_EBITDA, financialReportsRecord.getDebtEbitda())
                .set(FINANCIAL_REPORTS.R_AND_D_CAPEX, financialReportsRecord.getRAndDCapex())
                .set(FINANCIAL_REPORTS.CAPEX_REVENUE, financialReportsRecord.getCapexRevenue())
                .execute();
    }
}