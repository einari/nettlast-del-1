package no.brights.nettlast.api;

import java.time.Instant;

import no.brights.nettlast.domene.Prisomrade;

/**
 * Det klienten sender inn når en måling registreres.
 */
public record NyMaling(Prisomrade omrade, Instant tidspunkt, double lastMW) {
}
