package com.fund.invest.parser;

import com.fund.invest.config.properties.SmartLabProperties;
import com.fund.invest.mapper.FinancialRecordMapper;
import com.fund.invest.repository.FinancialReportRepository;
import db.tables.records.FinancialReportsRecord;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.mapstruct.factory.Mappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;


@Service
public class SmartLabParser {
    private static final Logger log = LoggerFactory.getLogger(SmartLabParser.class);
    private static final FinancialRecordMapper FINANCIAL_RECORD_MAPPER = Mappers.getMapper(FinancialRecordMapper.class);
    private static final String HEADER_YEARS_SELECTOR = "tr[class=header_row]";
    private static final String YEARS_TAG = "strong";
    public static final String LAST_REPORT = "LTM";

    private final FinancialReportRepository financialReportRepository;
    private final SmartLabProperties smartLabProperties;

    @Autowired
    public SmartLabParser(FinancialReportRepository financialReportRepository, SmartLabProperties smartLabProperties) {
        this.financialReportRepository = financialReportRepository;
        this.smartLabProperties = smartLabProperties;
    }

    public void parseFinancialData(String ticker, Integer targetYear) {
        try {
            Document document = fetchFinancialDocument(ticker);
            Optional<Integer> parseIndex = findParseIndexByYear(document, targetYear);

            parseIndex.ifPresent(index -> processFinancialRecord(ticker, document, index, targetYear));
        } catch (Exception e) {
            log.error("Failed to parse financial data for ticker: {}, year: {}", ticker, targetYear, e.getMessage());
        }
    }

    private Document fetchFinancialDocument(String ticker) throws IOException {
        String url = String.format(smartLabProperties.url(), ticker.toUpperCase());

        return Jsoup.connect(url)
                .userAgent(smartLabProperties.agent())
                .timeout(smartLabProperties.timeout())
                .followRedirects(true)
                .get();
    }

    private Optional<Integer> findParseIndexByYear(Document document, Integer targetYear) {
        Elements headerYears = extractHeaderYears(document);
        if (headerYears.isEmpty()) {
            log.warn("No header years found in the document");
            return Optional.empty();
        }

        OptionalInt index = IntStream.range(0, headerYears.size())
                .filter(i -> {
                    Element element = headerYears.get(i);
                    Integer year = parseYearFromElement(element);
                    return Objects.equals(year, targetYear) || isLtmElement(element);
                })
                .findFirst();

        if (index.isPresent()) {
            return Optional.of(index.getAsInt());
        }

        log.warn("Year {} not found in financial data headers", targetYear);
        return Optional.empty();
    }

    private Elements extractHeaderYears(Document document) {
        return document.select(HEADER_YEARS_SELECTOR)
                .select(YEARS_TAG);
    }

    private Integer parseYearFromElement(Element element) {
        try {
            return Integer.valueOf(element.text().trim());
        } catch (NumberFormatException e) {
            log.warn("Failed to parse year from element text: {}", element.text());
            return null;
        }
    }

    private boolean isLtmElement(Element element) {
        return LAST_REPORT.equals(element.text().trim());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    private void processFinancialRecord(String ticker, Document document, int parseIndex, Integer targetYear) {
        FinancialReportsRecord financialRecord = FINANCIAL_RECORD_MAPPER.mapToRecord(document, parseIndex);
        financialRecord.setTicker(ticker);
        financialRecord.setYear(targetYear);

        try {
            financialReportRepository.insertFinancialReport(financialRecord);
            log.info("Successfully parsed and saved financial data for ticker: {}, index: {}", ticker, parseIndex);

        } catch (Exception e) {
            String errorMessage = e.getMessage();
            log.error(errorMessage.substring(errorMessage.indexOf("ERROR")));
        }
    }

}
