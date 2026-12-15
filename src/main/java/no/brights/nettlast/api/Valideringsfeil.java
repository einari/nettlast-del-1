package no.brights.nettlast.api;

/**
 * Svaret ved ugyldig input: hvilket felt, og hva som er galt.
 */
public record Valideringsfeil(String felt, String melding) {
}
