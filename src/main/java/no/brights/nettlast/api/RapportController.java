package no.brights.nettlast.api;

import no.brights.nettlast.rapport.RapportGenerator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RapportController {

    private final RapportGenerator generator;

    public RapportController(RapportGenerator generator) {
        this.generator = generator;
    }

    @GetMapping(value = "/api/rapport", produces = MediaType.TEXT_PLAIN_VALUE)
    public String rapport() {
        return generator.lag();
    }
}
