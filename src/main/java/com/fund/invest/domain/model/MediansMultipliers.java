package com.fund.invest.domain.model;

import java.util.Objects;

/**
 * Value object representing median values of financial multipliers for a sector.
 */
public final class MediansMultipliers {
    private final String sector;
    private final Integer countCompanies;
    private final Float medianPe;
    private final Float medianPfcf;
    private final Float medianPbv;
    private final Float medianEvEbitda;
    private final Float medianDebtEbitda;
    private final Float medianRoe;
    private final Float medianEbitdaMargin;

    public MediansMultipliers(String sector, Integer countCompanies,
                              Float medianPe, Float medianPfcf, Float medianPbv,
                              Float medianEvEbitda, Float medianDebtEbitda,
                              Float medianRoe, Float medianEbitdaMargin) {
        this.sector = Objects.requireNonNull(sector, "sector must not be null");
        this.countCompanies = countCompanies;
        this.medianPe = medianPe;
        this.medianPfcf = medianPfcf;
        this.medianPbv = medianPbv;
        this.medianEvEbitda = medianEvEbitda;
        this.medianDebtEbitda = medianDebtEbitda;
        this.medianRoe = medianRoe;
        this.medianEbitdaMargin = medianEbitdaMargin;
    }

    public String getSector() {
        return sector;
    }

    public Integer getCountCompanies() {
        return countCompanies;
    }

    public Float getMedianPe() {
        return medianPe;
    }

    public Float getMedianPfcf() {
        return medianPfcf;
    }

    public Float getMedianPbv() {
        return medianPbv;
    }

    public Float getMedianEvEbitda() {
        return medianEvEbitda;
    }

    public Float getMedianDebtEbitda() {
        return medianDebtEbitda;
    }

    public Float getMedianRoe() {
        return medianRoe;
    }

    public Float getMedianEbitdaMargin() {
        return medianEbitdaMargin;
    }

    /**
     * Checks if all median values are present (not null).
     */
    public boolean isComplete() {
        return medianPe != null && medianPfcf != null && medianPbv != null
                && medianEvEbitda != null && medianDebtEbitda != null
                && medianRoe != null && medianEbitdaMargin != null;
    }

    /**
     * Validates that there are enough companies for meaningful analysis.
     */
    public boolean hasEnoughCompanies(int minimum) {
        return countCompanies != null && countCompanies >= minimum;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MediansMultipliers that = (MediansMultipliers) o;
        return Objects.equals(sector, that.sector)
                && Objects.equals(countCompanies, that.countCompanies)
                && Objects.equals(medianPe, that.medianPe)
                && Objects.equals(medianPfcf, that.medianPfcf)
                && Objects.equals(medianPbv, that.medianPbv)
                && Objects.equals(medianEvEbitda, that.medianEvEbitda)
                && Objects.equals(medianDebtEbitda, that.medianDebtEbitda)
                && Objects.equals(medianRoe, that.medianRoe)
                && Objects.equals(medianEbitdaMargin, that.medianEbitdaMargin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sector, countCompanies, medianPe, medianPfcf, medianPbv,
                medianEvEbitda, medianDebtEbitda, medianRoe, medianEbitdaMargin);
    }

    @Override
    public String toString() {
        return "MediansMultipliers{" +
                "sector='" + sector + '\'' +
                ", countCompanies=" + countCompanies +
                ", medianPe=" + medianPe +
                ", medianPfcf=" + medianPfcf +
                ", medianPbv=" + medianPbv +
                ", medianEvEbitda=" + medianEvEbitda +
                ", medianDebtEbitda=" + medianDebtEbitda +
                ", medianRoe=" + medianRoe +
                ", medianEbitdaMargin=" + medianEbitdaMargin +
                '}';
    }
}