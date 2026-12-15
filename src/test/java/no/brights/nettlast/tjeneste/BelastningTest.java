package no.brights.nettlast.tjeneste;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.MalingRepository;
import no.brights.nettlast.domene.Prisomrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BelastningTest {

    private static final Instant KL_08 = Instant.parse("2026-01-15T08:00:00Z");
    private static final Instant KL_09 = Instant.parse("2026-01-15T09:00:00Z");

    private LastService lastService;

    @BeforeEach
    void setUp() {
        lastService = new LastService(new MalingRepository());
    }

    @Test
    void belastning_bruker_siste_maling_og_avrunder_til_en_desimal() {
        lastService.registrer(new Maling(Prisomrade.NO4, KL_09, 2_000));
        lastService.registrer(new Maling(Prisomrade.NO4, KL_08, 2_900));

        assertThat(lastService.belastning(Prisomrade.NO4)).hasValueSatisfying(b -> {
            assertThat(b.sisteMaling().tidspunkt()).isEqualTo(KL_09);
            assertThat(b.kapasitetMW()).isEqualTo(3_000);
            assertThat(b.prosent()).isEqualTo(66.7);
        });
    }

    @Test
    void ingen_malinger_gir_ingen_belastning() {
        assertThat(lastService.belastning(Prisomrade.NO2)).isEmpty();
    }
}
