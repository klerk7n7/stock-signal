package com.fund.invest.mapper;

import db.tables.records.CandlesRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.tinkoff.piapi.contract.v1.HistoricCandle;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Mapper
public interface CandlesRecordMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "figi", source = "figi")
    @Mapping(target = "interval", source = "interval")
    @Mapping(target = "tradeDate", source = "row", qualifiedByName = "getTradeDate")
    @Mapping(target = "openPrice", source = "row", qualifiedByName = "getOpenPrice")
    @Mapping(target = "closePrice", source = "row", qualifiedByName = "getClosePrice")
    @Mapping(target = "highPrice", source = "row", qualifiedByName = "getHighPrice")
    @Mapping(target = "lowPrice", source = "row", qualifiedByName = "getLowPrice")
    @Mapping(target = "volume", source = "row", qualifiedByName = "getVolume")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CandlesRecord mapToRecord(HistoricCandle row, String figi, String interval);

    @Named("getTradeDate")
    default LocalDate getTradeDate(HistoricCandle row) {
        return Instant
                .ofEpochSecond(row.getTime().getSeconds())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    @Named("getOpenPrice")
    default double getOpenPrice(HistoricCandle row) {
        return getDoublePrice(row.getOpen());
    }

    @Named("getClosePrice")
    default double getClosePrice(HistoricCandle row) {
        return getDoublePrice(row.getClose());
    }

    @Named("getHighPrice")
    default double getHighPrice(HistoricCandle row) {
        return getDoublePrice(row.getHigh());
    }

    @Named("getLowPrice")
    default double getLowPrice(HistoricCandle row) {
        return getDoublePrice(row.getLow());
    }

    @Named("getVolume")
    default long getVolume(HistoricCandle row) {
        return row.getVolume();
    }

    private static double getDoublePrice(ru.tinkoff.piapi.contract.v1.Quotation price) {
        return price.getUnits() + price.getNano() / 1_000_000_000.0;
    }

}