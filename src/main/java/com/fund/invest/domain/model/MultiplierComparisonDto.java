package com.fund.invest.domain.model;

/**
 * DTO for multiplier comparison results.
 */
public record MultiplierComparisonDto(
    String multiplierName,
    Float companyValue,
    Float medianValue,
    Float difference,
    Float percentageDifference,
    boolean isBelowMedian,
    boolean isDataAvailable
) {
    public static MultiplierComparisonDto fromDomain(MultiplierComparison comparison) {
        return new MultiplierComparisonDto(
                comparison.getMultiplierName(),
                comparison.getCompanyValue(),
                comparison.getMedianValue(),
                comparison.getDifference(),
                comparison.getPercentageDifference(),
                comparison.isBelowMedian(),
                comparison.isDataAvailable()
        );
    }
}