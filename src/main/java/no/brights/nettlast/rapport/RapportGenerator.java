package no.brights.nettlast.rapport;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;

import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.MalingRepository;
import no.brights.nettlast.domene.Prisomrade;
import org.springframework.stereotype.Component;

/**
 * Lager en tekstrapport over lasten i alle prisområder.
 */
@Component
public class RapportGenerator {

    private final MalingRepository repository;

    public RapportGenerator(MalingRepository repository) {
        this.repository = repository;
    }

    public String lag() {
        StringBuilder rapport = new StringBuilder("LASTRAPPORT\n===========\n");
        List<String> varsler = new ArrayList<>();
        DoubleSummaryStatistics totalt = new DoubleSummaryStatistics();

        for (Prisomrade omrade : Prisomrade.values()) {
            DoubleSummaryStatistics last = repository.forOmrade(omrade).stream()
                    .mapToDouble(Maling::lastMW)
                    .summaryStatistics();
            rapport.append(linjeFor(omrade, last, varsler));
            totalt.combine(last);
        }

        rapport.append("-----------\n");
        if (totalt.getCount() > 0) {
            rapport.append("Totalt snitt: %d MW over %d målinger\n".formatted(Math.round(totalt.getAverage()), totalt.getCount()));
        }
        if (!varsler.isEmpty()) {
            rapport.append("VARSLER:\n");
            varsler.forEach(v -> rapport.append(" - ").append(v).append('\n'));
        }
        return rapport.toString();
    }

    private static String linjeFor(Prisomrade omrade, DoubleSummaryStatistics last, List<String> varsler) {
        String navn = "%s (%s)".formatted(omrade.name(), omrade.navn());
        if (last.getCount() == 0) {
            return navn + ": ingen målinger\n";
        }

        double prosent = last.getMax() / omrade.kapasitetMW() * 100;
        Status status = Status.for_(prosent);
        if (status.girVarsel()) {
            varsler.add(varselFor(omrade, status, prosent));
        }
        return "%s: snitt %d MW, topp %d MW av %d MW [%s]\n".formatted(
                navn, Math.round(last.getAverage()), Math.round(last.getMax()), omrade.kapasitetMW(), status.visning());
    }

    private static String varselFor(Prisomrade omrade, Status status, double prosent) {
        String hva = status == Status.OVERBELASTET ? "er overbelastet" : "har høy last";
        return "%s %s (%d%%)".formatted(omrade.name(), hva, Math.round(prosent));
    }
}
