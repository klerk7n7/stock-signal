package com.fund.invest.domain.analysis;

import com.fund.invest.domain.model.MediansMultipliers;
import com.fund.invest.domain.model.Multipliers;
import com.fund.invest.domain.model.StockAnalysis;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for formatting analysis results into human-readable text.
 * Follows Single Responsibility Principle - only handles formatting.
 */
@Service
public class AnalysisResultFormatter {
    
    /**
     * Format analysis result into a detailed text report.
     */
    public String formatAnalysisReport(StockAnalysis analysis) {
        if (analysis == null) {
            return "Analysis data is unavailable.";
        }
        
        StringBuilder report = new StringBuilder();
        report.append(String.format("Analysis Report for %s (%s)\n", 
                analysis.getTicker(), analysis.getSector()));
        report.append(String.format("Analysis Date: %s\n", analysis.getAnalysisDate()));
        report.append("=".repeat(50)).append("\n");
        
        // Price information
        report.append("PRICE ANALYSIS:\n");
        report.append(String.format("  Fair Price: %.2f\n", analysis.getFairPrice()));
        report.append(String.format("  Current Price: %.2f\n", analysis.getCurrentPrice()));
        report.append(String.format("  Discount: %.2f%%\n", 
                calculateDiscount(analysis.getFairPrice(), analysis.getCurrentPrice())));
        report.append(String.format("  Undervalued by Price: %s\n", 
                analysis.isUndervaluedByPrice() ? "YES" : "NO"));
        
        // Multipliers comparison
        report.append("\nMULTIPLIERS ANALYSIS:\n");
        report.append("  Multiplier    | Company | Median | Status\n");
        report.append("  -----------------------------------------\n");
        
        analysis.getComparisons().forEach(comparison -> {
            String status = comparison.isBelowMedian() ? "BELOW" : "ABOVE/EQUAL";
            report.append(String.format("  %-13s | %7.2f | %6.2f | %s\n",
                    comparison.getMultiplierName(),
                    comparison.getCompanyValue() != null ? comparison.getCompanyValue() : 0.0f,
                    comparison.getMedianValue() != null ? comparison.getMedianValue() : 0.0f,
                    status));
        });
        
        report.append(String.format("  Undervalued by Multipliers: %s\n", 
                analysis.isUndervaluedByMultipliers() ? "YES" : "NO"));
        
        // Recommendation
        report.append("\nRECOMMENDATION:\n");
        report.append(String.format("  Overall Undervalued: %s\n", 
                analysis.isUndervalued() ? "YES" : "NO"));
        report.append(String.format("  Recommendation: %s\n", 
                analysis.getRecommendation().toString()));
        
        // Target prices
        BigDecimal targetPrice = analysis.calculateTargetPrice(new BigDecimal("0.15"));
        BigDecimal stopLoss = analysis.calculateStopLoss(new BigDecimal("0.10"));
        
        if (targetPrice != null) {
            report.append(String.format("  Target Price (15%% margin): %.2f\n", targetPrice));
        }
        if (stopLoss != null) {
            report.append(String.format("  Stop Loss (10%% risk): %.2f\n", stopLoss));
        }
        
        return report.toString();
    }
    
    /**
     * Format analysis result into a concise summary for AI prompt.
     */
    public String formatForPrompt(StockAnalysis analysis) {
        if (analysis == null) {
            return "No analysis data available.";
        }
        
        Map<String, Object> params = new HashMap<>();
        params.put("ticker", analysis.getTicker());
        params.put("sector", analysis.getSector());
        params.put("analysisDate", analysis.getAnalysisDate());
        params.put("fairPrice", analysis.getFairPrice());
        params.put("currentPrice", analysis.getCurrentPrice());
        params.put("undervaluedByPrice", analysis.isUndervaluedByPrice());
        params.put("undervaluedByMultipliers", analysis.isUndervaluedByMultipliers());
        params.put("recommendation", analysis.getRecommendation().toString());
        
        // Build multipliers comparison text
        StringBuilder multipliersText = new StringBuilder();
        analysis.getComparisons().forEach(comparison -> {
            multipliersText.append(String.format("%s: Company=%.2f, Median=%.2f, BelowMedian=%s; ",
                    comparison.getMultiplierName(),
                    comparison.getCompanyValue() != null ? comparison.getCompanyValue() : 0.0f,
                    comparison.getMedianValue() != null ? comparison.getMedianValue() : 0.0f,
                    comparison.isBelowMedian()));
        });
        params.put("multipliersComparison", multipliersText.toString());
        
        return String.format(
                "Analysis of %s (%s) as of %s:\n" +
                "Fair Price: %.2f, Current Price: %.2f (Undervalued by Price: %s)\n" +
                "Multipliers: %s\n" +
                "Overall Undervalued: %s, Recommendation: %s",
                params.get("ticker"), params.get("sector"), params.get("analysisDate"),
                params.get("fairPrice"), params.get("currentPrice"), params.get("undervaluedByPrice"),
                params.get("multipliersComparison"),
                analysis.isUndervalued(), params.get("recommendation")
        );
    }
    
    /**
     * Format multipliers and medians for AI prompt template.
     */
    public Map<String, Object> createPromptParameters(Multipliers multipliers, 
                                                      MediansMultipliers medians,
                                                      BigDecimal fairPrice, 
                                                      BigDecimal currentPrice,
                                                      LocalDate analysisDate) {
        Map<String, Object> params = new HashMap<>();
        
        // Basic info
        params.put("ticker", multipliers.getTicker());
        params.put("sector", medians.getSector());
        params.put("analysisDate", analysisDate);
        params.put("year", analysisDate.getYear());
        
        // Medians
        params.put("medianPe", medians.getMedianPe());
        params.put("medianPfcf", medians.getMedianPfcf());
        params.put("medianPbv", medians.getMedianPbv());
        params.put("medianEvEbitda", medians.getMedianEvEbitda());
        params.put("medianDebtEbitda", medians.getMedianDebtEbitda());
        params.put("medianRoe", medians.getMedianRoe());
        params.put("medianEbitdaMargin", medians.getMedianEbitdaMargin());
        
        // Company multipliers
        params.put("pe", multipliers.getPe());
        params.put("pfcf", multipliers.getPfcf());
        params.put("pbv", multipliers.getPbv());
        params.put("evEbitda", multipliers.getEvEbitda());
        params.put("debtEbitda", multipliers.getDebtEbitda());
        params.put("roe", multipliers.getRoe());
        params.put("ebitdaMargin", multipliers.getEbitdaMargin());
        
        // Prices
        params.put("fairPrice", fairPrice);
        params.put("currentPrice", currentPrice);
        
        return params;
    }
    
    private BigDecimal calculateDiscount(BigDecimal fairPrice, BigDecimal currentPrice) {
        if (fairPrice == null || currentPrice == null || fairPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal difference = fairPrice.subtract(currentPrice);
        return difference.divide(fairPrice, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }
}