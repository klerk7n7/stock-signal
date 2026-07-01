package com.fund.invest.repository;

import com.fund.invest.domain.model.MediansMultipliers;
import com.fund.invest.domain.model.Multipliers;
import db.tables.records.FinancialReportsRecord;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Repository interface for financial report data.
 * Defines operations needed by domain layer, independent of infrastructure.
 */
public interface FinancialReportRepository {

    /**
     * Find median multipliers for a given sector and year.
     */
    Optional<MediansMultipliers> findMediansBySectorAndYear(String sector, Integer year);

    /**
     * Find multipliers for a specific ticker and year.
     */
    Optional<Multipliers> findMultipliersByTickerAndYear(String ticker, Integer year);

    /**
     * Calculate fair price for a ticker based on EPS and PE.
     */
    Optional<BigDecimal> calculateFairPrice(String ticker, Integer year);

    /**
     * Get closing price for a ticker on a specific date.
     */
    Optional<BigDecimal> findClosingPriceByDate(String ticker, LocalDate date);

    /**
     * Count number of companies in a sector with financial reports for a given year.
     */
    Integer countCompaniesBySectorAndYear(String sector, Integer year);

    /**
     * Add financial report
     */
    void insertFinancialReport(FinancialReportsRecord financialReportsRecord);

    /**
     * Check if sufficient data exists for analysis in a sector.
     */
    default boolean hasSufficientData(String sector, Integer year, int minimumCompanies) {
        Integer count = countCompaniesBySectorAndYear(sector, year);
        return count != null && count >= minimumCompanies;
    }
}