package com.fund.invest.config;

import com.fund.invest.service.CandlesService;
import com.fund.invest.domain.analysis.AnalysisResultFormatter;
import com.fund.invest.domain.analysis.AnalysisStrategy;
import com.fund.invest.domain.analysis.PromptTemplateService;
import com.fund.invest.domain.analysis.UndervaluationChecker;
import com.fund.invest.domain.analysis.ValueScreeningService;
import com.fund.invest.repository.FinancialReportRepository;
import com.fund.invest.repository.InstrumentRepository;
import com.fund.invest.parser.SmartLabParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration for domain services and repositories.
 */
@Configuration
public class DomainConfig {

    @Bean
    public PromptTemplateService promptTemplateService() {
        return new PromptTemplateService();
    }

    @Bean
    public UndervaluationChecker undervaluationChecker() {
        return new UndervaluationChecker();
    }

    @Bean
    public AnalysisResultFormatter analysisResultFormatter() {
        return new AnalysisResultFormatter();
    }

    @Bean
    public ValueScreeningService valueScreeningService(
            FinancialReportRepository financialReportRepository,
            InstrumentRepository instrumentRepository,
            PromptTemplateService promptTemplateService,
            UndervaluationChecker undervaluationChecker,
            AnalysisResultFormatter analysisResultFormatter,
            SmartLabParser smartLabParser,
            CandlesService candlesService) {
        return new ValueScreeningService(
                financialReportRepository,
                instrumentRepository,
                promptTemplateService,
                undervaluationChecker,
                analysisResultFormatter,
                smartLabParser,
                candlesService);
    }

    @Bean
    public List<AnalysisStrategy> analysisStrategies(ValueScreeningService valueScreeningService) {
        return List.of(valueScreeningService);
    }
}