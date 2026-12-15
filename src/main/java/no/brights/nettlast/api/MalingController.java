package no.brights.nettlast.api;

import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;
import no.brights.nettlast.domene.Maling;
import no.brights.nettlast.domene.Prisomrade;
import no.brights.nettlast.tjeneste.Belastning;
import no.brights.nettlast.tjeneste.LastService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MalingController {

    private final LastService lastService;

    public MalingController(LastService lastService) {
        this.lastService = lastService;
    }

    @PostMapping("/malinger")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrer(@Valid @RequestBody NyMaling ny) {
        lastService.registrer(new Maling(ny.omrade(), ny.tidspunkt(), ny.lastMW()));
    }

    @GetMapping("/omrader/{omrade}/snitt")
    public ResponseEntity<Double> snitt(@PathVariable Prisomrade omrade,
                                        @RequestParam Instant fra,
                                        @RequestParam Instant til) {
        return ResponseEntity.of(lastService.snittlast(omrade, fra, til));
    }

    @GetMapping("/omrader/{omrade}/topplast")
    public ResponseEntity<Maling> topplast(@PathVariable Prisomrade omrade) {
        return ResponseEntity.of(lastService.topplast(omrade));
    }

    @GetMapping("/omrader/{omrade}/belastning")
    public ResponseEntity<Belastning> belastning(@PathVariable Prisomrade omrade) {
        return ResponseEntity.of(lastService.belastning(omrade));
    }

    @GetMapping("/varsler")
    public List<Prisomrade> varsler() {
        return lastService.omraderMedHoyLast();
    }
}
