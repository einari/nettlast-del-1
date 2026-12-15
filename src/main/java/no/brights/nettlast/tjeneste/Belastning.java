package no.brights.nettlast.tjeneste;

import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.Prisomrade;

/**
 * Hvor hardt et område er belastet akkurat nå: siste måling sett mot kapasiteten.
 */
public record Belastning(Prisomrade omrade, Maling sisteMaling, int kapasitetMW, double prosent) {
}
