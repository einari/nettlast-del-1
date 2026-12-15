package no.brights.nettlast.rapport;

/**
 * Hvor hardt et område er belastet i rapporten, ut fra topplasten som prosent av kapasiteten.
 * Hvert nivå gjelder når prosenten er <em>over</em> grensen.
 */
enum Status {
    OVERBELASTET(100),
    HOY(90),
    NORMAL(50),
    LAV(Double.NEGATIVE_INFINITY);

    private final double overProsent;

    Status(double overProsent) {
        this.overProsent = overProsent;
    }

    static Status for_(double prosent) {
        for (Status status : values()) {
            if (prosent > status.overProsent) {
                return status;
            }
        }
        return LAV;
    }

    String visning() {
        return this == HOY ? "HØY" : name();
    }

    boolean girVarsel() {
        return this == OVERBELASTET || this == HOY;
    }
}
