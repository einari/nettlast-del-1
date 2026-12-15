package no.brights.nettlast.tjeneste;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.MalingRepository;
import no.brights.nettlast.domene.Prisomrade;
import org.springframework.stereotype.Service;

@Service
public class LastService {

    /** Andel av kapasiteten (i prosent) der et område regnes som høyt belastet. */
    public static final int VARSELGRENSE_PROSENT = 90;

    private final MalingRepository repository;

    public LastService(MalingRepository repository) {
        this.repository = repository;
    }

    public void registrer(Maling maling) {
        repository.lagre(maling);
    }

    /**
     * Gjennomsnittlig last i perioden. {@code fra} er inkludert, {@code til} er ikke inkludert.
     */
    public Optional<Double> snittlast(Prisomrade omrade, Instant fra, Instant til) {
        List<Maling> iPerioden = repository.forOmrade(omrade).stream()
                .filter(m -> !m.tidspunkt().isBefore(fra) && m.tidspunkt().isBefore(til))
                .toList();

        if (iPerioden.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(iPerioden.stream().mapToDouble(Maling::lastMW).sum() / iPerioden.size());
    }

    /**
     * Den høyeste målte lasten i området.
     */
    public Optional<Maling> topplast(Prisomrade omrade) {
        return repository.forOmrade(omrade).stream()
                .max(Comparator.comparingDouble(Maling::lastMW));
    }

    /**
     * Områder der den siste målingen er på eller over varselgrensen.
     */
    public List<Prisomrade> omraderMedHoyLast() {
        return Arrays.stream(Prisomrade.values())
                .filter(omrade -> sisteMaling(omrade)
                        .map(m -> prosentAvKapasitet(m, omrade) >= VARSELGRENSE_PROSENT)
                        .orElse(false))
                .toList();
    }

    /**
     * Siste måling sett mot kapasiteten, med prosent avrundet til én desimal.
     */
    public Optional<Belastning> belastning(Prisomrade omrade) {
        return sisteMaling(omrade).map(m -> new Belastning(
                omrade,
                m,
                omrade.kapasitetMW(),
                Math.round(prosentAvKapasitet(m, omrade) * 10) / 10.0));
    }

    private static double prosentAvKapasitet(Maling maling, Prisomrade omrade) {
        return maling.lastMW() / omrade.kapasitetMW() * 100;
    }

    private Optional<Maling> sisteMaling(Prisomrade omrade) {
        return repository.forOmrade(omrade).stream()
                .max(Comparator.comparing(Maling::tidspunkt));
    }
}
