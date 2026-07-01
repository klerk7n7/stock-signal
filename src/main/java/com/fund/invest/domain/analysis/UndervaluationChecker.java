package com.fund.invest.domain.analysis;

import com.fund.invest.domain.model.MediansMultipliers;
import com.fund.invest.domain.model.Multipliers;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Service for checking undervaluation criteria.
 * Follows Single Responsibility Principle - only handles undervaluation logic.
 */
@Service
public class UndervaluationChecker {
    
    private static final BigDecimal DEFAULT_DISCOUNT_THRESHOLD = new BigDecimal("0.8");
    
    /**
     * Check if a stock is undervalued based on multipliers comparison with sector medians.
     */
    public boolean isUndervaluedByMultipliers(Multipliers multipliers, MediansMultipliers medians) {
        Objects.requireNonNull(multipliers, "multipliers must not be null");
        Objects.requireNonNull(medians, "medians must not be null");
        
        return multipliers.isBelowMedians(medians);
    }
    
    /**
     * Check if a stock is undervalued based on price comparison with fair value.
     */
    public boolean isUndervaluedByPrice(BigDecimal fairPrice, BigDecimal currentPrice) {
        return isUndervaluedByPrice(fairPrice, currentPrice, DEFAULT_DISCOUNT_THRESHOLD);
    }
    
    /**
     * Check if a stock is undervalued with custom discount threshold.
     */
    public boolean isUndervaluedByPrice(BigDecimal fairPrice, BigDecimal currentPrice, BigDecimal discountThreshold) {
        if (fairPrice == null || currentPrice == null || discountThreshold == null) {
            return false;
        }
        
        if (fairPrice.compareTo(BigDecimal.ZERO) <= 0 || currentPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        BigDecimal thresholdPrice = fairPrice.multiply(discountThreshold);
        return currentPrice.compareTo(thresholdPrice) < 0;
    }
    
    /**
     * Calculate the discount percentage (how much below fair price).
     */
    public BigDecimal calculateDiscountPercentage(BigDecimal fairPrice, BigDecimal currentPrice) {
        if (fairPrice == null || currentPrice == null || fairPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal difference = fairPrice.subtract(currentPrice);
        return difference.divide(fairPrice, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }
    
    /**
     * Check if all required data is available for undervaluation analysis.
     */
    public boolean hasRequiredData(Multipliers multipliers, MediansMultipliers medians, 
                                   BigDecimal fairPrice, BigDecimal currentPrice) {
        return multipliers != null && multipliers.isComplete()
                && medians != null && medians.isComplete()
                && fairPrice != null && currentPrice != null;
    }
}