package com.fund.invest.service;

import com.fund.invest.api.InstrumentsClient;
import com.fund.invest.mapper.InstrumentsRecordMapper;
import com.fund.invest.repository.CandlesRepositoryImpl;
import db.tables.records.InstrumentsRecord;
import org.mapstruct.factory.Mappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tinkoff.piapi.contract.v1.Share;

import java.util.List;

@Service
public class InstrumentService {

    @Autowired
    private final CandlesRepositoryImpl candlesRepositoryImpl;

    @Autowired
    private final InstrumentsClient instrumentsClient;

    private static final Logger log = LoggerFactory.getLogger(InstrumentService.class);
    private static final InstrumentsRecordMapper mapper = Mappers.getMapper(InstrumentsRecordMapper.class);

    public InstrumentService(CandlesRepositoryImpl candlesRepositoryImpl, InstrumentsClient instrumentsClient) {
        this.candlesRepositoryImpl = candlesRepositoryImpl;
        this.instrumentsClient = instrumentsClient;
    }

    public void findAndSaveInstruments() {
        try {
            List<Share> allShares = instrumentsClient.getAllShares();
            List<InstrumentsRecord> instrumentsRecord = allShares.stream().map(mapper::mapToRecord).toList();
            candlesRepositoryImpl.insertInstruments(instrumentsRecord);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
    }

}
