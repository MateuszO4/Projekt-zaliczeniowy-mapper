package pl.cougotuje.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.cougotuje.SerwisKuchni;

@RestController
@RequestMapping("/api")
@Tag(name = "Kuchnia")
public class KuchniaController {
    private final SerwisKuchni kuchnia;

    public KuchniaController(SerwisKuchni kuchnia) {
        this.kuchnia = kuchnia;
    }

    @PostMapping("/skladniki")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodaj składnik")
    public Dto.SkladnikInfo dodajSkladnik(@Valid @RequestBody Dto.NowySkladnik dane) {
        return kuchnia.dodajSkladnik(dane);
    }

    @GetMapping("/skladniki")
    @Operation(summary = "Pobierz alfabetyczną listę składników i ich ID")
    public List<Dto.SkladnikInfo> skladniki() {
        return kuchnia.listaSkladnikow();
    }

    @PostMapping("/przepisy")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Zapisz przepis z wybranymi składnikami")
    public Dto.UtworzonyPrzepis dodajPrzepis(@Valid @RequestBody Dto.NowyPrzepis dane) {
        return kuchnia.dodajPrzepis(dane);
    }

    @GetMapping("/przepisy/{id}")
    @Operation(summary = "Pobierz instrukcję i wymagane składniki")
    public Dto.SzczegolyPrzepisu przepis(@PathVariable long id) {
        return kuchnia.szczegoly(id);
    }

    @PostMapping("/przepisy/szukaj")
    @Operation(summary = "Znajdź dania gotowe lub z jednym brakującym składnikiem")
    public Dto.Wynik szukaj(@Valid @RequestBody Dto.Zapytanie dane) {
        return kuchnia.szukaj(dane);
    }
}
