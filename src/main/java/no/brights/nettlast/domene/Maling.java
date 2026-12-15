package no.brights.nettlast.domene;

import java.time.Instant;

/**
 * Én måling av last (i megawatt) i et prisområde på et gitt tidspunkt.
 */
public record Maling(Prisomrade omrade, Instant tidspunkt, double lastMW) {
}
