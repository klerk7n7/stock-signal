package com.fund.invest.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root representing a complete stock analysis.
 * Contains business logic for determining investment recommendations.
 */
public final class StockAnalysis {
    private final String ticker;
    private final String sector;
    private final LocalDate analysisDate;
    private final Multipliers multipliers;
    private final MediansMultipliers sectorMedians;
    @Getter
    private final BigDecimal fairPrice;
    private final BigDecimal currentPrice;
    private final List<MultiplierComparison> comparisons;
    private final boolean isUndervaluedByMultipliers;
    private final boolean isUndervaluedByPrice;

    private StockAnalysis(Builder builder) {
        this.ticker = Objects.requireNonNull(builder.ticker, "ticker must not be null");
        this.sector = Objects.requireNonNull(builder.sector, "sector must not be null");
        this.analysisDate = Objects.requireNonNull(builder.analysisDate, "analysisDate must not be null");
        this.multipliers = Objects.requireNonNull(builder.multipliers, "multipliers must not be null");
        this.sectorMedians = Objects.requireNonNull(builder.sectorMedians, "sectorMedians must not be null");
        this.fairPrice = builder.fairPrice;
        this.currentPrice = builder.currentPrice;
        this.comparisons = builder.comparisons != null ? new ArrayList<>(builder.comparisons) : new ArrayList<>();
        this.isUndervaluedByMultipliers = builder.isUndervaluedByMultipliers;
        this.isUndervaluedByPrice = builder.isUndervaluedByPrice;
        validate();
    }

    private void validate() {
        if (!multipliers.getTicker().equals(ticker)) {
            throw new IllegalArgumentException("Multipliers ticker must match analysis ticker");
        }
        if (!sectorMedians.getSector().equals(sector)) {
            throw new IllegalArgumentException("Sector medians must match analysis sector");
        }
        if (fairPrice != null && fairPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Fair price must be positive");
        }
        if (currentPrice != null && currentPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Current price must be positive");
        }
    }

    public String getTicker() {
        return ticker;
    }

    public String getSector() {
        return sector;
    }

    public LocalDate getAnalysisDate() {
        return analysisDate;
    }

    public Multipliers getMultipliers() {
        return multipliers;
    }

    public MediansMultipliers getSectorMedians() {
        return sectorMedians;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public List<MultiplierComparison> getComparisons() {
        return Collections.unmodifiableList(comparisons);
    }

    public boolean isUndervaluedByMultipliers() {
        return isUndervaluedByMultipliers;
    }

    public boolean isUndervaluedByPrice() {
        return isUndervaluedByPrice;
    }

    /**
     * Determines if the stock is undervalued based on both multipliers and price.
     */
    public boolean isUndervalued() {
        return isUndervaluedByMultipliers && isUndervaluedByPrice;
    }

    /**
     * Generates investment recommendation based on analysis.
     */
    public Recommendation getRecommendation() {
        if (!isDataComplete()) {
            return Recommendation.INSUFFICIENT_DATA;
        }
        if (isUndervalued()) {
            return Recommendation.BUY;
        }
        if (isUndervaluedByMultipliers || isUndervaluedByPrice) {
            return Recommendation.HOLD;
        }
        return Recommendation.SELL;
    }

    /**
     * Calculates target price based on fair price with a margin of safety.
     */
    public BigDecimal calculateTargetPrice(BigDecimal marginOfSafety) {
        if (fairPrice == null || marginOfSafety == null) {
            return null;
        }
        return fairPrice.multiply(BigDecimal.ONE.subtract(marginOfSafety));
    }

    /**
     * Calculates stop loss price based on current price and volatility.
     */
    public BigDecimal calculateStopLoss(BigDecimal riskPercentage) {
        if (currentPrice == null || riskPercentage == null) {
            return null;
        }
        return currentPrice.multiply(BigDecimal.ONE.subtract(riskPercentage));
    }

    private boolean isDataComplete() {
        return multipliers.isComplete()
                && sectorMedians.isComplete()
                && fairPrice != null
                && currentPrice != null;
    }

    public enum Recommendation {
        BUY, HOLD, SELL, INSUFFICIENT_DATA
    }

    /**
     * Builder pattern for constructing StockAnalysis.
     */
    public static class Builder {
        private String ticker;
        private String sector;
        private LocalDate analysisDate;
        private Multipliers multipliers;
        private MediansMultipliers sectorMedians;
        private BigDecimal fairPrice;
        private BigDecimal currentPrice;
        private List<MultiplierComparison> comparisons = new ArrayList<>();
        private boolean isUndervaluedByMultipliers;
        private boolean isUndervaluedByPrice;

        public Builder ticker(String ticker) {
            this.ticker = ticker;
            return this;
        }

        public Builder sector(String sector) {
            this.sector = sector;
            return this;
        }

        public Builder analysisDate(LocalDate analysisDate) {
            this.analysisDate = analysisDate;
            return this;
        }

        public Builder multipliers(Multipliers multipliers) {
            this.multipliers = multipliers;
            return this;
        }

        public Builder sectorMedians(MediansMultipliers sectorMedians) {
            this.sectorMedians = sectorMedians;
            return this;
        }

        public Builder fairPrice(BigDecimal fairPrice) {
            this.fairPrice = fairPrice;
            return this;
        }

        public Builder currentPrice(BigDecimal currentPrice) {
            this.currentPrice = currentPrice;
            return this;
        }

        public Builder comparisons(List<MultiplierComparison> comparisons) {
            this.comparisons = comparisons;
            return this;
        }

        public Builder isUndervaluedByMultipliers(boolean isUndervaluedByMultipliers) {
            this.isUndervaluedByMultipliers = isUndervaluedByMultipliers;
            return this;
        }

        public Builder isUndervaluedByPrice(boolean isUndervaluedByPrice) {
            this.isUndervaluedByPrice = isUndervaluedByPrice;
            return this;
        }

        public StockAnalysis build() {
            return new StockAnalysis(this);
        }
    }
}