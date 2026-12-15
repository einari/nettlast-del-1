package no.brights.nettlast.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import no.brights.nettlast.tjeneste.LastService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MalingController.class)
class MalingControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private LastService lastService;

    @Test
    void gyldig_maling_registreres() throws Exception {
        mvc.perform(post("/api/malinger").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"omrade":"NO1","tidspunkt":"2026-01-15T08:00:00Z","lastMW":8400}"""))
                .andExpect(status().isCreated());

        verify(lastService).registrer(any());
    }

    @Test
    void negativ_last_gir_400_med_feltnavn() throws Exception {
        mvc.perform(post("/api/malinger").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"omrade":"NO1","tidspunkt":"2026-01-15T08:00:00Z","lastMW":-5}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felt").value("lastMW"))
                .andExpect(jsonPath("$.melding").value("må være 0 eller større"));

        verify(lastService, never()).registrer(any());
    }

    @Test
    void manglende_omrade_gir_400_med_feltnavn() throws Exception {
        mvc.perform(post("/api/malinger").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tidspunkt":"2026-01-15T08:00:00Z","lastMW":100}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felt").value("omrade"));
    }
}
