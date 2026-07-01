package com.fund.invest.mapper;

import db.tables.records.FinancialReportsRecord;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Mapper
public interface FinancialRecordMapper {

    Logger log = LoggerFactory.getLogger(FinancialRecordMapper.class);

    @Mapping(target = "id", source = "doc", ignore = true)
    @Mapping(target = "reportDate", source = "doc", qualifiedByName = "getReportDate")
    @Mapping(target = "revenue", source = "doc", qualifiedByName = "getRevenue")
    @Mapping(target = "operatingIncome", source = "doc", qualifiedByName = "getOperatingIncome")
    @Mapping(target = "ebitda", source = "doc", qualifiedByName = "getEbitda")
    @Mapping(target = "netIncome", source = "doc", qualifiedByName = "getNetIncome")
    @Mapping(target = "ocf", source = "doc", qualifiedByName = "getOcf")
    @Mapping(target = "capex", source = "doc", qualifiedByName = "getCapex")
    @Mapping(target = "fcf", source = "doc", qualifiedByName = "getFcf")
    @Mapping(target = "divYield", source = "doc", qualifiedByName = "getDivYield")
    @Mapping(target = "divPayoutRatio", source = "doc", qualifiedByName = "getDivPayoutRatio")
    @Mapping(target = "opex", source = "doc", qualifiedByName = "getOpex")
    @Mapping(target = "amortization", source = "doc", qualifiedByName = "getAmortization")
    @Mapping(target = "employmentExpenses", source = "doc", qualifiedByName = "getEmploymentExpenses")
    @Mapping(target = "assets", source = "doc", qualifiedByName = "getAssets")
    @Mapping(target = "netAssets", source = "doc", qualifiedByName = "getNetAssets")
    @Mapping(target = "debt", source = "doc", qualifiedByName = "getDebt")
    @Mapping(target = "cash", source = "doc", qualifiedByName = "getCash")
    @Mapping(target = "netDebt", source = "doc", qualifiedByName = "getNetDebt")
    @Mapping(target = "commonShare", source = "doc", qualifiedByName = "getCommonShare")
    @Mapping(target = "numberOfShares", source = "doc", qualifiedByName = "getNumberOfShares")
    @Mapping(target = "freeFloat", source = "doc", qualifiedByName = "getFreeFloat")
    @Mapping(target = "marketCap", source = "doc", qualifiedByName = "getMarketCap")
    @Mapping(target = "ev", source = "doc", qualifiedByName = "getEv")
    @Mapping(target = "bookValue", source = "doc", qualifiedByName = "getBookValue")
    @Mapping(target = "eps", source = "doc", qualifiedByName = "getEps")
    @Mapping(target = "fcfShare", source = "doc", qualifiedByName = "getFcfShare")
    @Mapping(target = "bvShare", source = "doc", qualifiedByName = "getBvShare")
    @Mapping(target = "ebitdaMargin", source = "doc", qualifiedByName = "getEbitdaMargin")
    @Mapping(target = "netMargin", source = "doc", qualifiedByName = "getNetMargin")
    @Mapping(target = "fcfYield", source = "doc", qualifiedByName = "getFcfYield")
    @Mapping(target = "roe", source = "doc", qualifiedByName = "getRoe")
    @Mapping(target = "roa", source = "doc", qualifiedByName = "getRoa")
    @Mapping(target = "pe", source = "doc", qualifiedByName = "getPe")
    @Mapping(target = "pfcf", source = "doc", qualifiedByName = "getPfcf")
    @Mapping(target = "ps", source = "doc", qualifiedByName = "getPs")
    @Mapping(target = "pbv", source = "doc", qualifiedByName = "getPbv")
    @Mapping(target = "evEbitda", source = "doc", qualifiedByName = "getEvEbitda")
    @Mapping(target = "debtEbitda", source = "doc", qualifiedByName = "getDebtEbitda")
    @Mapping(target = "RAndDCapex", source = "doc", qualifiedByName = "getRAndDCapex")
    @Mapping(target = "capexRevenue", source = "doc", qualifiedByName = "getCapexRevenue")
    FinancialReportsRecord mapToRecord(Document doc, @Context Integer parseIndex);

    @Named("getReportDate")
    default LocalDate getReportDate(Document doc, @Context Integer parseIndex) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        Optional<String> reportDate = doc.select("tr[field=date]")
                .stream()
                .findFirst()
                .map(element -> element
                        .select("td:not([class])")
                        .get(parseIndex)
                        .text()
                        .trim()
                );
        return reportDate.map(s -> LocalDate.parse(s, dateTimeFormatter)).orElse(null);
    }

    @Named("getRevenue")
    default BigDecimal getRevenue(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=revenue]");
    }

    @Named("getOperatingIncome")
    default BigDecimal getOperatingIncome(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=operating_income]");
    }

    @Named("getEbitda")
    default BigDecimal getEbitda(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=ebitda]");
    }

    @Named("getNetIncome")
    default BigDecimal getNetIncome(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=net_income]");
    }

    @Named("getOcf")
    default BigDecimal getOcf(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=ocf]");
    }

    @Named("getCapex")
    default BigDecimal getCapex(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=capex]");
    }

    @Named("getFcf")
    default BigDecimal getFcf(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=fcf]");
    }

    @Named("getDivYield")
    default String getDivYield(Document doc, @Context Integer parseIndex) {
        return castToString(doc, parseIndex, "tr[field=div_yield]");
    }

    @Named("getDivPayoutRatio")
    default String getDivPayoutRatio(Document doc, @Context Integer parseIndex) {
        return castToString(doc, parseIndex, "tr[field=div_payout_ratio]");
    }

    @Named("getOpex")
    default BigDecimal getOpex(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=opex]");
    }

    @Named("getAmortization")
    default BigDecimal getAmortization(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=amortization]");
    }

    @Named("getEmploymentExpenses")
    default BigDecimal getEmploymentExpenses(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=employment_expenses]");
    }

    @Named("getAssets")
    default BigDecimal getAssets(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=assets]");
    }

    @Named("getNetAssets")
    default BigDecimal getNetAssets(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=net_assets]");
    }

    @Named("getDebt")
    default BigDecimal getDebt(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=debt]");
    }

    @Named("getCash")
    default BigDecimal getCash(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=cash]");
    }

    @Named("getNetDebt")
    default BigDecimal getNetDebt(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=net_debt]");
    }

    @Named("getCommonShare")
    default BigDecimal getCommonShare(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=common_share]");
    }

    @Named("getNumberOfShares")
    default BigDecimal getNumberOfShares(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=number_of_shares]");
    }

    @Named("getFreeFloat")
    default BigDecimal getFreeFloat(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=free_float]");
    }

    @Named("getMarketCap")
    default BigDecimal getMarketCap(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=market_cap]");
    }

    @Named("getEv")
    default BigDecimal getEv(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=ev]");
    }

    @Named("getBookValue")
    default BigDecimal getBookValue(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=book_value]");
    }

    @Named("getEps")
    default BigDecimal getEps(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=eps]");
    }

    @Named("getFcfShare")
    default BigDecimal getFcfShare(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=fcf_share]");
    }

    @Named("getBvShare")
    default BigDecimal getBvShare(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=bv_share]");
    }

    @Named("getEbitdaMargin")
    default BigDecimal getEbitdaMargin(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=ebitda_margin]");
    }

    @Named("getNetMargin")
    default String getNetMargin(Document doc, @Context Integer parseIndex) {
        return castToString(doc, parseIndex, "tr[field=net_margin]");
    }

    @Named("getFcfYield")
    default String getFcfYield(Document doc, @Context Integer parseIndex) {
        return castToString(doc, parseIndex, "tr[field=fcf_yield]");
    }

    @Named("getRoe")
    default BigDecimal getRoe(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=roe]");
    }

    @Named("getRoa")
    default String getRoa(Document doc, @Context Integer parseIndex) {
        return castToString(doc, parseIndex, "tr[field=roa]");
    }

    @Named("getPe")
    default BigDecimal getPe(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=p_e]");
    }

    @Named("getPfcf")
    default BigDecimal getPfcf(Document doc, @Context Integer parseIndex) {
        System.out.println("debug");
        BigDecimal bigDecimal = castToBigDecimal(doc, parseIndex, "tr[field=p_fcf]");
        return bigDecimal;
    }

    @Named("getPs")
    default BigDecimal getPs(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=p_s]");
    }

    @Named("getPbv")
    default BigDecimal getPbv(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=p_bv]");
    }

    @Named("getEvEbitda")
    default BigDecimal getEvEbitda(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=ev_ebitda]");
    }

    @Named("getDebtEbitda")
    default BigDecimal getDebtEbitda(Document doc, @Context Integer parseIndex) {
        return castToBigDecimal(doc, parseIndex, "tr[field=debt_ebitda]");
    }

    @Named("getRAndDCapex")
    default String getRAndDCapex(Document doc, @Context Integer parseIndex) {
        return castToString(doc, parseIndex, "tr[field=r_and_d_capex]");
    }

    @Named("getCapexRevenue")
    default String getCapexRevenue(Document doc, @Context Integer parseIndex) {
        return castToString(doc, parseIndex, "tr[field=capex_revenue]");
    }

    private static String castToString(Document doc, int parseIndex, String tag) {
        Optional<String> value = extractValue(doc.select(tag), parseIndex);
        return value.orElse("");
    }

    private static BigDecimal castToBigDecimal(Document doc, Integer parseIndex, String tag) {
        return extractValue(doc.select(tag), parseIndex)
                .flatMap(FinancialRecordMapper::parseBigDecimalSafe)
                .orElse(BigDecimal.ZERO);
    }

    private static Optional<String> extractValue(Elements select, int parseIndex) {
        return select.stream()
                .findFirst()
                .map(element -> Optional.ofNullable(element)
                        .map(value -> value.select("td:not([class])"))
                        .map(value -> value.get(parseIndex).text().trim())
                        .map(value -> value.replaceAll("\\s", ""))
                        .map(value -> value.replace("%", ""))
                        .filter(value -> !value.isEmpty())
                        .orElse("")
                );
    }

    private static Optional<BigDecimal> parseBigDecimalSafe(String value) {
        try {
            return Optional.of(new BigDecimal(value));
        } catch (NumberFormatException e) {
            log.debug("Failed to parse numeric value: {}", value);
            return Optional.empty();
        }
    }
}