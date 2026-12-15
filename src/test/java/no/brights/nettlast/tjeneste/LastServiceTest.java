package no.brights.nettlast.tjeneste;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.MalingRepository;
import no.brights.nettlast.domene.Prisomrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LastServiceTest {

    private static final Instant KL_08 = Instant.parse("2026-01-15T08:00:00Z");
    private static final Instant KL_09 = Instant.parse("2026-01-15T09:00:00Z");
    private static final Instant KL_10 = Instant.parse("2026-01-15T10:00:00Z");

    private LastService lastService;

    @BeforeEach
    void setUp() {
        lastService = new LastService(new MalingRepository());
    }

    @Test
    void snittlast_er_gjennomsnittet_av_malingene_i_perioden() {
        lastService.registrer(new Maling(Prisomrade.NO1, KL_08.plusSeconds(60), 6_000));
        lastService.registrer(new Maling(Prisomrade.NO1, KL_09.plusSeconds(60), 7_000));

        assertThat(lastService.snittlast(Prisomrade.NO1, KL_08, KL_10)).contains(6_500.0);
    }

    @Test
    void snittlast_tar_med_maling_akkurat_ved_fra() {
        lastService.registrer(new Maling(Prisomrade.NO1, KL_08, 5_000));

        assertThat(lastService.snittlast(Prisomrade.NO1, KL_08, KL_10)).contains(5_000.0);
    }

    @Test
    void snittlast_utelater_maling_akkurat_ved_til() {
        lastService.registrer(new Maling(Prisomrade.NO1, KL_10, 5_000));

        assertThat(lastService.snittlast(Prisomrade.NO1, KL_08, KL_10)).isEmpty();
    }

    @Test
    void topplast_er_den_hoyeste_malingen() {
        lastService.registrer(new Maling(Prisomrade.NO3, KL_08, 3_100));
        lastService.registrer(new Maling(Prisomrade.NO3, KL_09, 4_200));
        lastService.registrer(new Maling(Prisomrade.NO3, KL_10, 3_800));

        assertThat(lastService.topplast(Prisomrade.NO3))
                .map(Maling::lastMW)
                .contains(4_200.0);
    }

    @Test
    void omrade_over_varselgrensen_gir_varsel() {
        lastService.registrer(new Maling(Prisomrade.NO4, KL_08, 2_800));   // 93 % av 3 000

        assertThat(lastService.omraderMedHoyLast()).containsExactly(Prisomrade.NO4);
    }

    @Test
    void omrade_under_varselgrensen_gir_ikke_varsel() {
        lastService.registrer(new Maling(Prisomrade.NO4, KL_08, 2_600));   // 87 % av 3 000

        assertThat(lastService.omraderMedHoyLast()).isEmpty();
    }
}
