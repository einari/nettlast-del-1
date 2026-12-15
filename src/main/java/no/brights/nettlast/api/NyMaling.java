package no.brights.nettlast.api;

import java.time.Instant;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import no.brights.nettlast.domene.Prisomrade;

/**
 * Det klienten sender inn når en måling registreres.
 */
public record NyMaling(
        @NotNull(message = "må fylles ut") Prisomrade omrade,
        @NotNull(message = "må fylles ut") Instant tidspunkt,
        @PositiveOrZero(message = "må være 0 eller større") double lastMW) {
}
