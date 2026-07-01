package com.fund.invest.domain.analysis;

import com.fund.invest.service.CandlesService;
import com.fund.invest.domain.model.*;
import com.fund.invest.repository.FinancialReportRepository;
import com.fund.invest.repository.InstrumentRepository;
import com.fund.invest.parser.SmartLabParser;
import db.tables.records.CandlesRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Domain service implementing value screening strategy.
 * Delegates template loading, undervaluation checking, and formatting to specialized services.
 */
@Service
public class ValueScreeningService implements AnalysisStrategy {
    private static final Logger log = LoggerFactory.getLogger(ValueScreeningService.class);

    private static final int MINIMUM_COMPANIES = 5;
    private static final String TEMPLATE_NAME = "value_screening_prompt.txt";

    private final FinancialReportRepository financialReportRepository;
    private final InstrumentRepository instrumentRepository;
    private final PromptTemplateService promptTemplateService;
    private final UndervaluationChecker undervaluationChecker;
    private final AnalysisResultFormatter analysisResultFormatter;
    private final CandlesService candlesService;

    @Autowired
    public ValueScreeningService(
            FinancialReportRepository financialReportRepository,
            InstrumentRepository instrumentRepository,
            PromptTemplateService promptTemplateService,
            UndervaluationChecker undervaluationChecker,
            AnalysisResultFormatter analysisResultFormatter,
            SmartLabParser smartLabParser,
            CandlesService candlesService) {
        this.financialReportRepository = financialReportRepository;
        this.instrumentRepository = instrumentRepository;
        this.promptTemplateService = promptTemplateService;
        this.undervaluationChecker = undervaluationChecker;
        this.analysisResultFormatter = analysisResultFormatter;
        this.candlesService = candlesService;
    }

    @Override
    public String analyze(String ticker, LocalDate analysisDate, String sector) {
        log.debug("Starting value screening analysis for ticker: {}, date: {}", ticker, analysisDate);
        Integer year = analysisDate.getYear();

        Optional<Multipliers> multipliersOpt = financialReportRepository.findMultipliersByTickerAndYear(ticker, year);
        Optional<MediansMultipliers> mediansOpt = financialReportRepository.findMediansBySectorAndYear(sector, year);
        Optional<BigDecimal> fairPriceOpt = financialReportRepository.calculateFairPrice(ticker, year);
        Optional<BigDecimal> closingPrice = resolveClosingPrice(ticker, analysisDate);

        if (multipliersOpt.isEmpty() || mediansOpt.isEmpty() || fairPriceOpt.isEmpty() || closingPrice.isEmpty()) {
            log.debug("Missing data for ticker {}: multipliers={}, medians={}, fairPrice={}, currentPrice={}",
                    ticker, multipliersOpt.isPresent(), mediansOpt.isPresent(),
                    fairPriceOpt.isPresent(), closingPrice.isPresent());
            return null;
        }

        Multipliers multipliers = multipliersOpt.get();
        MediansMultipliers medians = mediansOpt.get();
        BigDecimal fairPrice = fairPriceOpt.get();
        BigDecimal currentPrice = closingPrice.get();

        boolean isUndervaluedByMultipliers = undervaluationChecker.isUndervaluedByMultipliers(multipliers, medians);
        boolean isUndervaluedByPrice = undervaluationChecker.isUndervaluedByPrice(fairPrice, currentPrice);
        List<MultiplierComparison> comparisons = createComparisons(multipliers, medians);

        return generateAnalysisPrompt(multipliers, medians, fairPrice, currentPrice, analysisDate);
    }

    @Override
    public StrategyType getType() {
        return StrategyType.VALUE_SCREENING;
    }

    @Override
    public String getDescription() {
        return "Value screening strategy based on financial multipliers comparison with sector medians";
    }

    /**
     * Generate AI prompt for analysis using template service.
     */
    public String generateAnalysisPrompt(Multipliers multipliers, MediansMultipliers medians,
                                         BigDecimal fairPrice, BigDecimal currentPrice,
                                         LocalDate analysisDate) {
        try {
            var params = analysisResultFormatter.createPromptParameters(multipliers, medians, fairPrice, currentPrice, analysisDate);
            return promptTemplateService.loadTemplate(TEMPLATE_NAME, params);
        } catch (Exception e) {
            log.error("Failed to generate analysis prompt", e);
            return analysisResultFormatter.formatForPrompt(
                    new StockAnalysis.Builder()
                            .ticker(multipliers.getTicker())
                            .sector(medians.getSector())
                            .analysisDate(analysisDate)
                            .multipliers(multipliers)
                            .sectorMedians(medians)
                            .fairPrice(fairPrice)
                            .currentPrice(currentPrice)
                            .build()
            );
        }
    }

    public boolean canAnalyze(String ticker, LocalDate analysisDate, String sector) {
        if (ticker == null || analysisDate == null || sector == null) return false;
        return hasSufficientSectorData(sector, analysisDate.getYear());
    }

    public String getSector(String ticker) {
        return instrumentRepository.findSectorByTicker(ticker).orElse(null);
    }

    public boolean hasSufficientSectorData(String sector, Integer year) {
        return financialReportRepository.hasSufficientData(sector, year, MINIMUM_COMPANIES);
    }

    /**
     * Format analysis result into human-readable report.
     */
    public String formatAnalysisReport(StockAnalysis analysis) {
        return analysisResultFormatter.formatAnalysisReport(analysis);
    }

    private Optional<BigDecimal> resolveClosingPrice(String ticker, LocalDate analysisDate) {
        return financialReportRepository.findClosingPriceByDate(ticker, analysisDate)
                .or(() -> candlesService.saveCandles(ticker, analysisDate, analysisDate)
                        .flatMap(candlesService::getCandleById)
                        .map(CandlesRecord::getClosePrice));
    }

    private List<MultiplierComparison> createComparisons(Multipliers multipliers, MediansMultipliers medians) {
        List<MultiplierComparison> comparisons = new ArrayList<>();

        comparisons.add(new MultiplierComparison("PE", multipliers.getPe(), medians.getMedianPe()));
        comparisons.add(new MultiplierComparison("PFCF", multipliers.getPfcf(), medians.getMedianPfcf()));
        comparisons.add(new MultiplierComparison("PBV", multipliers.getPbv(), medians.getMedianPbv()));
        comparisons.add(new MultiplierComparison("EV/EBITDA", multipliers.getEvEbitda(), medians.getMedianEvEbitda()));
        comparisons.add(new MultiplierComparison("Debt/EBITDA", multipliers.getDebtEbitda(), medians.getMedianDebtEbitda()));
        comparisons.add(new MultiplierComparison("ROE", multipliers.getRoe(), medians.getMedianRoe()));
        comparisons.add(new MultiplierComparison("EBITDA Margin", multipliers.getEbitdaMargin(), medians.getMedianEbitdaMargin()));

        return comparisons;
    }
}