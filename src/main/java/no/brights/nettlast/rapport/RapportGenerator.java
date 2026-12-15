package no.brights.nettlast.rapport;

import java.util.ArrayList;
import java.util.List;

import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.MalingRepository;
import no.brights.nettlast.domene.Prisomrade;
import org.springframework.stereotype.Component;

/**
 * Lager en tekstrapport over lasten i alle prisområder.
 *
 * Skrevet i en fart for en demo for to år siden. "Den virker, ikke rør den."
 */
@Component
public class RapportGenerator {

    private final MalingRepository repo;

    public RapportGenerator(MalingRepository repo) {
        this.repo = repo;
    }

    public String lag() {
        String r = "";
        r = r + "LASTRAPPORT\n";
        r = r + "===========\n";
        List<String> varsler = new ArrayList<>();
        double totalt = 0;
        int antall = 0;
        for (Prisomrade o : Prisomrade.values()) {
            List<Maling> m = repo.forOmrade(o);
            if (m.size() == 0) {
                r = r + o.name() + " (" + o.navn() + "): ingen målinger\n";
                continue;
            }
            double sum = 0;
            double maks = 0;
            for (int i = 0; i < m.size(); i++) {
                sum = sum + m.get(i).lastMW();
                if (m.get(i).lastMW() > maks) {
                    maks = m.get(i).lastMW();
                }
            }
            double snitt = sum / m.size();
            totalt = totalt + sum;
            antall = antall + m.size();
            double p = maks / o.kapasitetMW() * 100;
            String status = "";
            if (p > 100) {
                status = "OVERBELASTET";
                varsler.add(o.name() + " er overbelastet (" + Math.round(p) + "%)");
            } else if (p > 90) {
                status = "HØY";
                varsler.add(o.name() + " har høy last (" + Math.round(p) + "%)");
            } else if (p > 50) {
                status = "NORMAL";
            } else {
                status = "LAV";
            }
            r = r + o.name() + " (" + o.navn() + "): snitt " + Math.round(snitt) + " MW, topp " + Math.round(maks)
                    + " MW av " + o.kapasitetMW() + " MW [" + status + "]\n";
        }
        r = r + "-----------\n";
        if (antall > 0) {
            r = r + "Totalt snitt: " + Math.round(totalt / antall) + " MW over " + antall + " målinger\n";
        }
        if (varsler.size() > 0) {
            r = r + "VARSLER:\n";
            for (String v : varsler) {
                r = r + " - " + v + "\n";
            }
        }
        return r;
    }
}
