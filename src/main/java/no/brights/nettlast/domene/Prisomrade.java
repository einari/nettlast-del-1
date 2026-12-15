package no.brights.nettlast.domene;

/**
 * De fem prisområdene i det norske strømnettet.
 * Kapasitetene er fiktive tall laget for øvingen.
 */
public enum Prisomrade {
    NO1("Øst-Norge", 9_000),
    NO2("Sørvest-Norge", 7_500),
    NO3("Midt-Norge", 4_500),
    NO4("Nord-Norge", 3_000),
    NO5("Vest-Norge", 4_000);

    private final String navn;
    private final int kapasitetMW;

    Prisomrade(String navn, int kapasitetMW) {
        this.navn = navn;
        this.kapasitetMW = kapasitetMW;
    }

    public String navn() {
        return navn;
    }

    public int kapasitetMW() {
        return kapasitetMW;
    }
}
