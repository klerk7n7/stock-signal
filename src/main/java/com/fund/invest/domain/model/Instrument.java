package com.fund.invest.domain.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Domain entity representing a financial instrument (stock, bond, etc.).
 */
public final class Instrument {
    private final String figi;
    private final String ticker;
    private final String name;
    private final String sector;
    private final String currency;
    private final String exchange;
    private final LocalDate ipoDate;
    private final String countryOfRisk;
    private final String shareType;
    private final boolean dividendYieldFlag;
    private final boolean forQualifiedInvestorsFlag;


    public Instrument(String figi,
                      String ticker,
                      String name,
                      String sector,
                      String currency,
                      String exchange,
                      LocalDate ipoDate,
                      String countryOfRisk,
                      String shareType,
                      boolean dividendYieldFlag,
                      boolean forQualifiedInvestorsFlag) {
        this.figi = figi;
        this.ticker = ticker;
        this.name = name;
        this.sector = sector;
        this.currency = currency;
        this.exchange = exchange;
        this.ipoDate = ipoDate;
        this.countryOfRisk = countryOfRisk;
        this.shareType = shareType;
        this.dividendYieldFlag = dividendYieldFlag;
        this.forQualifiedInvestorsFlag = forQualifiedInvestorsFlag;
    }

    private Instrument(Builder builder) {
        this.figi = Objects.requireNonNull(builder.figi, "figi must not be null");
        this.ticker = Objects.requireNonNull(builder.ticker, "ticker must not be null");
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.sector = builder.sector;
        this.currency = Objects.requireNonNull(builder.currency, "currency must not be null");
        this.exchange = Objects.requireNonNull(builder.exchange, "exchange must not be null");
        this.ipoDate = builder.ipoDate;
        this.countryOfRisk = Objects.requireNonNull(builder.countryOfRisk, "countryOfRisk must not be null");
        this.shareType = Objects.requireNonNull(builder.shareType, "shareType must not be null");
        this.dividendYieldFlag = builder.dividendYieldFlag;
        this.forQualifiedInvestorsFlag = builder.forQualifiedInvestorsFlag;
        validate();
    }

    private void validate() {
        if (figi.isBlank()) {
            throw new IllegalArgumentException("FIGI cannot be blank");
        }
        if (ticker.isBlank()) {
            throw new IllegalArgumentException("Ticker cannot be blank");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
    }

    public String getFigi() {
        return figi;
    }

    public String getTicker() {
        return ticker;
    }

    public String getName() {
        return name;
    }

    public String getSector() {
        return sector;
    }

    public String getCurrency() {
        return currency;
    }

    public String getExchange() {
        return exchange;
    }

    public LocalDate getIpoDate() {
        return ipoDate;
    }

    public String getCountryOfRisk() {
        return countryOfRisk;
    }

    public String getShareType() {
        return shareType;
    }

    public boolean isDividendYieldFlag() {
        return dividendYieldFlag;
    }

    public boolean isForQualifiedInvestorsFlag() {
        return forQualifiedInvestorsFlag;
    }

    /**
     * Checks if the instrument is traded on a specific exchange.
     */
    public boolean isTradedOn(String exchangeCode) {
        return exchange.equalsIgnoreCase(exchangeCode);
    }

    /**
     * Checks if the instrument is from a specific country.
     */
    public boolean isFromCountry(String countryCode) {
        return countryOfRisk.equalsIgnoreCase(countryCode);
    }

    /**
     * Checks if the instrument belongs to a specific sector.
     */
    public boolean isInSector(String targetSector) {
        return sector != null && sector.equalsIgnoreCase(targetSector);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Instrument that = (Instrument) o;
        return Objects.equals(figi, that.figi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(figi);
    }

    @Override
    public String toString() {
        return "Instrument{" +
                "figi='" + figi + '\'' +
                ", ticker='" + ticker + '\'' +
                ", name='" + name + '\'' +
                ", sector='" + sector + '\'' +
                ", currency='" + currency + '\'' +
                ", exchange='" + exchange + '\'' +
                ", ipoDate=" + ipoDate +
                ", countryOfRisk='" + countryOfRisk + '\'' +
                ", shareType='" + shareType + '\'' +
                ", dividendYieldFlag=" + dividendYieldFlag +
                ", forQualifiedInvestorsFlag=" + forQualifiedInvestorsFlag +
                '}';
    }

    /**
     * Builder pattern for constructing Instrument.
     */
    public static class Builder {
        private String figi;
        private String ticker;
        private String name;
        private String sector;
        private String currency;
        private String exchange;
        private LocalDate ipoDate;
        private String countryOfRisk;
        private String shareType;
        private boolean dividendYieldFlag;
        private boolean forQualifiedInvestorsFlag;

        public Builder figi(String figi) {
            this.figi = figi;
            return this;
        }

        public Builder ticker(String ticker) {
            this.ticker = ticker;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder sector(String sector) {
            this.sector = sector;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder exchange(String exchange) {
            this.exchange = exchange;
            return this;
        }

        public Builder ipoDate(LocalDate ipoDate) {
            this.ipoDate = ipoDate;
            return this;
        }

        public Builder countryOfRisk(String countryOfRisk) {
            this.countryOfRisk = countryOfRisk;
            return this;
        }

        public Builder shareType(String shareType) {
            this.shareType = shareType;
            return this;
        }

        public Builder dividendYieldFlag(boolean dividendYieldFlag) {
            this.dividendYieldFlag = dividendYieldFlag;
            return this;
        }

        public Builder forQualifiedInvestorsFlag(boolean forQualifiedInvestorsFlag) {
            this.forQualifiedInvestorsFlag = forQualifiedInvestorsFlag;
            return this;
        }

        public Instrument build() {
            return new Instrument(this);
        }
    }
}