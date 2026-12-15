package no.brights.nettlast.rapport;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.MalingRepository;
import no.brights.nettlast.domene.Prisomrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RapportGeneratorTest {

    private static final Instant KL_08 = Instant.parse("2026-01-15T08:00:00Z");
    private static final Instant KL_09 = Instant.parse("2026-01-15T09:00:00Z");

    private MalingRepository repository;
    private RapportGenerator generator;

    @BeforeEach
    void setUp() {
        repository = new MalingRepository();
        generator = new RapportGenerator(repository);
    }

    private void maling(Prisomrade omrade, Instant tidspunkt, double lastMW) {
        repository.lagre(new Maling(omrade, tidspunkt, lastMW));
    }

    @Test
    void tom_rapport_sier_ingen_malinger_for_hvert_omrade() {
        String rapport = generator.lag();

        assertThat(rapport).contains("NO1 (Øst-Norge): ingen målinger", "NO5 (Vest-Norge): ingen målinger");
        assertThat(rapport).doesNotContain("Totalt snitt", "VARSLER");
    }

    @Test
    void rapporten_viser_snitt_og_topp_mot_kapasiteten() {
        maling(Prisomrade.NO3, KL_08, 3_000);
        maling(Prisomrade.NO3, KL_09, 4_000);

        assertThat(generator.lag()).contains("NO3 (Midt-Norge): snitt 3500 MW, topp 4000 MW av 4500 MW [NORMAL]");
    }

    @Test
    void halvparten_av_kapasiteten_er_lav() {
        maling(Prisomrade.NO1, KL_08, 4_500);   // 50 %

        assertThat(generator.lag()).contains("NO1 (Øst-Norge): snitt 4500 MW, topp 4500 MW av 9000 MW [LAV]");
    }

    @Test
    void like_over_halvparten_er_normal() {
        maling(Prisomrade.NO1, KL_08, 4_600);   // 51 %

        assertThat(generator.lag()).contains("[NORMAL]");
    }

    @Test
    void nitti_prosent_er_fortsatt_normal() {
        maling(Prisomrade.NO4, KL_08, 2_700);   // 90 %

        assertThat(generator.lag()).contains("[NORMAL]").doesNotContain("VARSLER");
    }

    @Test
    void nittien_prosent_er_hoy_og_gir_varsel() {
        maling(Prisomrade.NO4, KL_08, 2_730);   // 91 %

        assertThat(generator.lag()).contains("[HØY]", "VARSLER:", " - NO4 har høy last (91%)");
    }

    @Test
    void over_kapasiteten_er_overbelastet_og_gir_varsel() {
        maling(Prisomrade.NO4, KL_08, 3_300);   // 110 %

        assertThat(generator.lag()).contains("[OVERBELASTET]", " - NO4 er overbelastet (110%)");
    }

    @Test
    void totalsnittet_regnes_over_alle_malinger() {
        maling(Prisomrade.NO1, KL_08, 4_000);
        maling(Prisomrade.NO2, KL_08, 6_000);

        assertThat(generator.lag()).contains("Totalt snitt: 5000 MW over 2 målinger");
    }
}
