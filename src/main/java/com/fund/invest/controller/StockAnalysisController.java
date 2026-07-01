package com.fund.invest.controller;

import com.fund.invest.domain.model.AnalysisRequest;
import com.fund.invest.service.AnalyzeStockService;
import com.fund.invest.service.CandlesService;
import com.fund.invest.service.InstrumentService;
import com.fund.invest.parser.SmartLabParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;


@RestController
@RequestMapping("/api/v1")
@Tag(name = "Stock Analysis", description = "API for analyzing stocks using various strategies")
public class StockAnalysisController {

    private final AnalyzeStockService analyzeStockService;
    private final CandlesService candlesService;
    private final InstrumentService instrumentService;
    private final SmartLabParser smartLabParser;

    public StockAnalysisController(AnalyzeStockService analyzeStockService, CandlesService candlesService, InstrumentService instrumentService, SmartLabParser smartLabParser) {
        this.analyzeStockService = analyzeStockService;
        this.candlesService = candlesService;
        this.instrumentService = instrumentService;
        this.smartLabParser = smartLabParser;
    }

    @GetMapping("/instruments/candels")
    @Operation(summary = "Получить свечи цены на акции",
            description = "Получить свечи цены на акции за указанный период по тикету")
    public ResponseEntity<?> getCandelsByTicketTradeDate(@RequestParam("ticket") String ticket,
                                                         @RequestParam("fromDate") LocalDate fromDate,
                                                         @RequestParam("toDate") LocalDate toDate) {
        candlesService.saveCandles(ticket, fromDate, toDate);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/instruments")
    @Operation(summary = "Получить список акций",
            description = "Получить список акций")
    public ResponseEntity<?> getAllInstruments() {
        instrumentService.findAndSaveInstruments();
        return ResponseEntity.ok().build();
    }


    @GetMapping("/report")
    @Operation(summary = "Получить финансовую отчетность",
            description = "Получить финансовую отчетность за указанный год по ticker")
    public ResponseEntity<?> getReport(@RequestParam("ticker") String ticker, @RequestParam("parseYear") Integer parseYear) {
        smartLabParser.parseFinancialData(ticker, parseYear);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/analysis")
    @Operation(summary = "Analyze a stock",
            description = "Perform analysis using specified strategy (default: VALUE_SCREENING)")
    public ResponseEntity<String> analyzeStock(@Valid @RequestBody AnalysisRequest request) {
        String response = analyzeStockService.execute(request);
        if (response == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }
}