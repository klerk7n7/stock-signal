package com.fund.invest.service;

import com.fund.invest.domain.model.AnalysisRequest;
import com.fund.invest.domain.model.Instrument;
import com.fund.invest.domain.analysis.ValueScreeningService;
import com.fund.invest.domain.analysis.AnalysisStrategy;
import com.fund.invest.repository.InstrumentRepository;
import com.fund.invest.domain.analysis.AnalysisStrategy.StrategyType;
import com.fund.invest.service.ai.StockAnalysisAIService;
import com.fund.invest.parser.SmartLabParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Use case for analyzing stocks.
 */
@Service
public class AnalyzeStockService {
    private static final Logger log = LoggerFactory.getLogger(AnalyzeStockService.class);

    private final Map<StrategyType, AnalysisStrategy> strategies;
    private final SmartLabParser smartLabParser;
    private final InstrumentRepository instrumentRepository;
    private final ValueScreeningService valueScreeningService;
    private final static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final StockAnalysisAIService stockAnalysisAIService;

    public AnalyzeStockService(List<AnalysisStrategy> strategyList, SmartLabParser smartLabParser, InstrumentRepository instrumentRepository, ValueScreeningService valueScreeningService, StockAnalysisAIService stockAnalysisAIService) {
        this.strategies = strategyList
                .stream()
                .collect(Collectors.toMap(AnalysisStrategy::getType, Function.identity()));
        this.smartLabParser = smartLabParser;
        this.instrumentRepository = instrumentRepository;
        this.valueScreeningService = valueScreeningService;
        this.stockAnalysisAIService = stockAnalysisAIService;
    }

    /**
     * Execute stock analysis based on request.
     */
    public String execute(AnalysisRequest request) {
        log.info("Executing stock analysis for ticker: {}, strategy: {}",
                request.ticker(), request.strategyType());

        String analysis;

        try {
            StrategyType strategyType = parseStrategyType(request.strategyType());
            AnalysisStrategy strategy = strategies.get(strategyType);
            LocalDate analysisDate = LocalDate.parse(request.analysisDate(), formatter);

            if (strategy == null) {
                log.warn("Strategy not found: {}", strategyType);
                throw new IllegalArgumentException("Unsupported strategy: " + strategyType);
            }

            String sector = valueScreeningService.getSector(request.ticker());
            List<Instrument> instrumentsBySection = instrumentRepository.findBySector(sector);
            instrumentsBySection
                    .forEach(i -> smartLabParser.parseFinancialData(i.getTicker(), analysisDate.getYear()));

            boolean isAnalyze = strategy.canAnalyze(request.ticker(), analysisDate, sector);
            if (!isAnalyze) {
                log.info("Strategy {} cannot analyze ticker {}", strategyType, request.ticker());
                return null;

            }

            analysis = strategy.analyze(request.ticker(), analysisDate, sector);
        } catch (Exception e) {
            log.error("Failed to analyze stock {}: {}", request.ticker(), e.getMessage(), e);
            throw new AnalysisException("Analysis failed for ticker: " + request.ticker(), e);
        }

        return stockAnalysisAIService.analyzeStock(analysis);
    }

    private StrategyType parseStrategyType(String strategyType) {
        try {
            return StrategyType.valueOf(strategyType.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid strategy type: {}, defaulting to VALUE_SCREENING", strategyType);
            return StrategyType.VALUE_SCREENING;
        }
    }

    public static class AnalysisException extends RuntimeException {
        public AnalysisException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}