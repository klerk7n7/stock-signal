package com.fund.invest.domain.analysis;

import java.time.LocalDate;

/**
 * Interface for different stock analysis strategies.
 */
public interface AnalysisStrategy {

    /**
     * Analyze a stock using this strategy.
     *
     * @param ticker       stock ticker
     * @param analysisDate date of analysis
     * @param sector       sector of analysis
     * @return analysis result, or null if analysis cannot be performed
     */
    String analyze(String ticker, LocalDate analysisDate, String sector);

    /**
     * Get the type of this strategy.
     */
    StrategyType getType();

    /**
     * Check if this strategy can analyze the given ticker (e.g., data availability).
     */
    boolean canAnalyze(String ticker, LocalDate analysisDate, String sector);

    /**
     * Get a description of the strategy for UI purposes.
     */
    String getDescription();

    enum StrategyType {
        VALUE_SCREENING
    }
}