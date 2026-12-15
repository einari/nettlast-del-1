package no.brights.nettlast.domene;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Repository;

/**
 * Enkel lagring i minnet. Godt nok for øvingen; i virkeligheten ville dette vært en database.
 */
@Repository
public class MalingRepository {

    private final List<Maling> malinger = new CopyOnWriteArrayList<>();

    public void lagre(Maling maling) {
        malinger.add(maling);
    }

    public List<Maling> forOmrade(Prisomrade omrade) {
        return malinger.stream()
                .filter(m -> m.omrade() == omrade)
                .toList();
    }

    public List<Maling> alle() {
        return List.copyOf(malinger);
    }

    public void tom() {
        malinger.clear();
    }
}
