package com.fund.invest.domain.model;

import lombok.Getter;

import java.util.Objects;

/**
 * Value object representing comparison between a company's multiplier and sector median.
 */
@Getter
public final class MultiplierComparison {
    private final String multiplierName;
    private final Float companyValue;
    private final Float medianValue;
    private final Float difference;
    private final boolean isBelowMedian;

    public MultiplierComparison(String multiplierName, Float companyValue, Float medianValue) {
        this.multiplierName = Objects.requireNonNull(multiplierName, "multiplierName must not be null");
        this.companyValue = companyValue;
        this.medianValue = medianValue;
        this.difference = calculateDifference(companyValue, medianValue);
        this.isBelowMedian = companyValue != null && medianValue != null && companyValue < medianValue;
    }

    private Float calculateDifference(Float companyValue, Float medianValue) {
        if (companyValue == null || medianValue == null) {
            return null;
        }
        return companyValue - medianValue;
    }

    public boolean isBelowMedian() {
        return isBelowMedian;
    }

    public boolean isDataAvailable() {
        return companyValue != null && medianValue != null;
    }

    /**
     * Returns the percentage difference relative to median.
     */
    public Float getPercentageDifference() {
        if (difference == null || medianValue == null || medianValue == 0) {
            return null;
        }
        return (difference / medianValue) * 100;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MultiplierComparison that = (MultiplierComparison) o;
        return isBelowMedian == that.isBelowMedian
                && Objects.equals(multiplierName, that.multiplierName)
                && Objects.equals(companyValue, that.companyValue)
                && Objects.equals(medianValue, that.medianValue)
                && Objects.equals(difference, that.difference);
    }

    @Override
    public int hashCode() {
        return Objects.hash(multiplierName, companyValue, medianValue, difference, isBelowMedian);
    }

    @Override
    public String toString() {
        return "MultiplierComparison{" +
                "multiplierName='" + multiplierName + '\'' +
                ", companyValue=" + companyValue +
                ", medianValue=" + medianValue +
                ", difference=" + difference +
                ", isBelowMedian=" + isBelowMedian +
                '}';
    }
}