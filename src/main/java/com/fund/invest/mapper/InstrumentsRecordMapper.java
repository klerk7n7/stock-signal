package com.fund.invest.mapper;

import db.tables.records.InstrumentsRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.tinkoff.piapi.contract.v1.Share;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper
public interface InstrumentsRecordMapper {
    @Mapping(target = "id", source = "row", ignore = true)
    @Mapping(target = "ipoDate", source = "row", qualifiedByName = "getIpoDate")
    @Mapping(target = "createdAt", source = "row", ignore = true)
    @Mapping(target = "updatedAt", source = "row", ignore = true)
    InstrumentsRecord mapToRecord(Share row);

    @Named("getIpoDate")
    default OffsetDateTime getIpoDate(Share row) {
        return Instant.ofEpochSecond(row.getIpoDate().getSeconds(), row.getIpoDate().getNanos())
                .atOffset(ZoneOffset.UTC);
    }
}
