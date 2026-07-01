package com.fund.invest.repository;

import com.fund.invest.domain.model.Instrument;
import db.tables.records.InstrumentsRecord;

import java.util.List;
import java.util.Optional;


public interface InstrumentRepository {

    /**
     * Find instrument by ticker.
     */
    Optional<Instrument> findByTicker(String ticker);
    
    /**
     * Find all instruments in a given sector.
     */
    List<Instrument> findBySector(String sector);
    
    /**
     * Find sector of a company by its ticker.
     */
    Optional<String> findSectorByTicker(String ticker);
    
    /**
     * Save or update an instrument.
     */
    void save(InstrumentsRecord instrumentsRecord);
    
    /**
     * Save multiple instruments in batch.
     */
    void saveAll(List<InstrumentsRecord> instrumentsRecord);
    
    /**
     * Check if instrument exists by ticker.
     */
    boolean existsByTicker(String ticker);
}