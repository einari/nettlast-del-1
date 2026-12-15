# Nettlast — øvingsprosjektet for AI-dagen

En liten Spring Boot-tjeneste som tar imot målinger av last (megawatt) i de fem prisområdene i
strømnettet, og svarer på spørsmål om snittlast, topplast og områder med høy last.
Tallene og kapasitetene er fiktive.

Prosjektet er **bevisst ufullstendig**. Det har feil, mangler og en klasse ingen tør å røre.
Det er det dere skal jobbe med sammen med GitHub Copilot.

## Kom i gang

Krever Java 25 og Maven (eller IntelliJ, som har begge).

**Enklest:** bruk DevContainer-en (Java 25, Maven, VS Code-utvidelser og GitHub Copilot er ferdig satt opp).
- GitHub Codespaces: *Code → Codespaces → Create codespace on main*, eller
- Lokalt: installer Docker + VS Code med *Dev Containers*-utvidelsen, åpne mappen og velg *Reopen in Container*.

Logg inn på GitHub Copilot i VS Code første gang du åpner containeren.

```bash
mvn test                  # én test feiler med vilje
mvn spring-boot:run       # starter på http://localhost:8080
```

Prøv API-et med `requests.http` (IntelliJ HTTP Client / VS Code REST Client) eller `curl`:

```bash
curl -X POST localhost:8080/api/malinger -H 'Content-Type: application/json' \
  -d '{"omrade":"NO1","tidspunkt":"2026-01-15T08:00:00Z","lastMW":8400}'
curl localhost:8080/api/omrader/NO1/topplast
curl localhost:8080/api/rapport
```

## Struktur

| Pakke | Hva |
| --- | --- |
| `domene` | `Prisomrade` (NO1–NO5 med kapasitet), `Maling`, `MalingRepository` (i minnet) |
| `tjeneste` | `LastService` — snittlast, topplast, områder med høy last |
| `api` | REST-endepunktene under `/api` |
| `rapport` | `RapportGenerator` — en tekstrapport. Legacy. "Den virker, ikke rør den." |

## Endepunkter

| Metode | Sti | Svar |
| --- | --- | --- |
| `POST` | `/api/malinger` | 201 — registrerer en måling |
| `GET` | `/api/omrader/{omrade}/snitt?fra=…&til=…` | snittlast i perioden (`fra` inkludert, `til` ikke) |
| `GET` | `/api/omrader/{omrade}/topplast` | den høyeste målingen |
| `GET` | `/api/omrader/{omrade}/belastning` | siste måling, kapasitet og prosent (404 uten målinger) |
| `GET` | `/api/varsler` | områder der siste måling er ≥ 90 % av kapasiteten |
| `GET` | `/api/rapport` | tekstrapport for alle områder |

## Tips

- Lag en egen gren før dere begynner: `git switch -c min-ai-dag`.
- Commit ofte. `git diff` og `git restore .` er de beste vennene deres når agenten har tatt feil vei.
