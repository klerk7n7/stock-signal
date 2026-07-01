package com.fund.invest.domain.model;

import java.util.Objects;

/**
 * Value object representing financial multipliers for a company.
 */
public final class Multipliers {
    private final String ticker;
    private final Float pe;
    private final Float pfcf;
    private final Float pbv;
    private final Float evEbitda;
    private final Float debtEbitda;
    private final Float roe;
    private final Float ebitdaMargin;

    public Multipliers(String ticker, Float pe, Float pfcf, Float pbv, Float evEbitda,
                       Float debtEbitda, Float roe, Float ebitdaMargin) {
        this.ticker = Objects.requireNonNull(ticker, "ticker must not be null");
        this.pe = pe;
        this.pfcf = pfcf;
        this.pbv = pbv;
        this.evEbitda = evEbitda;
        this.debtEbitda = debtEbitda;
        this.roe = roe;
        this.ebitdaMargin = ebitdaMargin;
    }

    public String getTicker() {
        return ticker;
    }

    public Float getPe() {
        return pe;
    }

    public Float getPfcf() {
        return pfcf;
    }

    public Float getPbv() {
        return pbv;
    }

    public Float getEvEbitda() {
        return evEbitda;
    }

    public Float getDebtEbitda() {
        return debtEbitda;
    }

    public Float getRoe() {
        return roe;
    }

    public Float getEbitdaMargin() {
        return ebitdaMargin;
    }

    /**
     * Checks if all multipliers are present (not null).
     */
    public boolean isComplete() {
        return pe != null && pfcf != null && pbv != null && evEbitda != null
                && debtEbitda != null && roe != null && ebitdaMargin != null;
    }

    /**
     * Compares each multiplier with median values to determine undervaluation.
     */
    public boolean isBelowMedians(MediansMultipliers medians) {
        if (pe == null || medians.getMedianPe() == null) return false;
        if (pfcf == null || medians.getMedianPfcf() == null) return false;
        if (pbv == null || medians.getMedianPbv() == null) return false;
        if (evEbitda == null || medians.getMedianEvEbitda() == null) return false;
        if (debtEbitda == null || medians.getMedianDebtEbitda() == null) return false;
        if (roe == null || medians.getMedianRoe() == null) return false;
        if (ebitdaMargin == null || medians.getMedianEbitdaMargin() == null) return false;

        return pe < medians.getMedianPe()
                && pfcf < medians.getMedianPfcf()
                && pbv < medians.getMedianPbv()
                && evEbitda < medians.getMedianEvEbitda()
                && debtEbitda < medians.getMedianDebtEbitda()
                && roe < medians.getMedianRoe()
                && ebitdaMargin < medians.getMedianEbitdaMargin();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Multipliers that = (Multipliers) o;
        return Objects.equals(ticker, that.ticker)
                && Objects.equals(pe, that.pe)
                && Objects.equals(pfcf, that.pfcf)
                && Objects.equals(pbv, that.pbv)
                && Objects.equals(evEbitda, that.evEbitda)
                && Objects.equals(debtEbitda, that.debtEbitda)
                && Objects.equals(roe, that.roe)
                && Objects.equals(ebitdaMargin, that.ebitdaMargin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticker, pe, pfcf, pbv, evEbitda, debtEbitda, roe, ebitdaMargin);
    }

    @Override
    public String toString() {
        return "Multipliers{" +
                "ticker='" + ticker + '\'' +
                ", pe=" + pe +
                ", pfcf=" + pfcf +
                ", pbv=" + pbv +
                ", evEbitda=" + evEbitda +
                ", debtEbitda=" + debtEbitda +
                ", roe=" + roe +
                ", ebitdaMargin=" + ebitdaMargin +
                '}';
    }
}