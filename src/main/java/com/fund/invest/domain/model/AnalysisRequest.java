package com.fund.invest.domain.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record AnalysisRequest(
    @NotBlank(message = "Ticker cannot be blank")
    @Size(min = 2, max = 10, message = "Ticker must be between 2 and 10 characters")
    String ticker,
    
    @NotNull(message = "Analysis date cannot be null")
    @PastOrPresent(message = "Analysis date cannot be in the future")
    @JsonFormat(pattern = "dd-MM-yyyy")
    String analysisDate,
    
    String strategyType
) {
    public AnalysisRequest {
        if (strategyType == null || strategyType.isBlank()) {
            strategyType = "VALUE_SCREENING";
        }
    }
}