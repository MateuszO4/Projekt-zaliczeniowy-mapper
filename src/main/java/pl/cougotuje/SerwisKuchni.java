package pl.cougotuje;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.cougotuje.api.Dto;
import pl.cougotuje.model.Przepis;
import pl.cougotuje.model.Skladnik;
import pl.cougotuje.repozytorium.PrzepisRepository;
import pl.cougotuje.repozytorium.SkladnikRepository;

@Service
@Transactional(readOnly = true)
public class SerwisKuchni {
    private final SkladnikRepository skladniki;
    private final PrzepisRepository przepisy;

    public SerwisKuchni(SkladnikRepository skladniki, PrzepisRepository przepisy) {
        this.skladniki = skladniki;
        this.przepisy = przepisy;
    }

    @Transactional
    public Dto.SkladnikInfo dodajSkladnik(Dto.NowySkladnik dane) {
        try {
            Skladnik skladnik = skladniki.saveAndFlush(new Skladnik(dane.nazwa()));
            return new Dto.SkladnikInfo(skladnik.getId(), skladnik.getNazwa());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Składnik o nazwie „" + dane.nazwa() + "” już istnieje.", e);
        }
    }

    public List<Dto.SkladnikInfo> listaSkladnikow() {
        return opiszSkladniki(skladniki.findAll());
    }

    @Transactional
    public Dto.UtworzonyPrzepis dodajPrzepis(Dto.NowyPrzepis dane) {
        Set<Long> wymaganeIds = new LinkedHashSet<>(dane.skladnikIds());
        List<Skladnik> wymagane = pobierzIstniejace(wymaganeIds);
        Przepis przepis = new Przepis(dane.nazwa().strip(), dane.instrukcja().strip(), wymagane);
        return new Dto.UtworzonyPrzepis(przepisy.save(przepis).getId());
    }

    public Dto.SzczegolyPrzepisu szczegoly(long id) {
        Przepis przepis = przepisy.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono przepisu o ID " + id + "."));
        return new Dto.SzczegolyPrzepisu(przepis.getId(), przepis.getNazwa(),
                przepis.getInstrukcja(), opiszSkladniki(przepis.getSkladniki()));
    }

    public Dto.Wynik szukaj(Dto.Zapytanie zapytanie) {
        Set<Long> dostepneIds = new HashSet<>(zapytanie.dostepneSkladnikIds());
        pobierzIstniejace(dostepneIds);

        List<Dto.GotoweDanie> gotowe = new ArrayList<>();
        List<Dto.NiepelneDanie> brakujeJednego = new ArrayList<>();
        List<Przepis> wszystkie = przepisy.pobierzZeSkladnikami();
        wszystkie.sort(Comparator.comparing(Przepis::getNazwa, polskiAlfabet()).thenComparing(Przepis::getId));
        for (Przepis przepis : wszystkie) {
            List<Skladnik> brakujace = przepis.getSkladniki().stream()
                    .filter(skladnik -> !dostepneIds.contains(skladnik.getId()))
                    .toList();
            if (brakujace.isEmpty()) {
                gotowe.add(new Dto.GotoweDanie(przepis.getId(), przepis.getNazwa()));
            } else if (brakujace.size() == 1) {
                brakujeJednego.add(new Dto.NiepelneDanie(przepis.getId(), przepis.getNazwa(),
                        brakujace.getFirst().getNazwa()));
            }
        }
        return new Dto.Wynik(gotowe, brakujeJednego);
    }

    private List<Skladnik> pobierzIstniejace(Set<Long> ids) {
        List<Skladnik> znalezione = skladniki.findAllById(ids);
        if (znalezione.size() != ids.size()) {
            Set<Long> nieznane = new LinkedHashSet<>(ids);
            znalezione.forEach(skladnik -> nieznane.remove(skladnik.getId()));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nieznane ID składników: " + nieznane + ".");
        }
        return znalezione;
    }

    private List<Dto.SkladnikInfo> opiszSkladniki(Collection<Skladnik> produkty) {
        return produkty.stream()
                .sorted(Comparator.comparing(Skladnik::getNazwa, polskiAlfabet()).thenComparing(Skladnik::getId))
                .map(s -> new Dto.SkladnikInfo(s.getId(), s.getNazwa()))
                .toList();
    }

    private Collator polskiAlfabet() {
        Collator alfabet = Collator.getInstance(Locale.forLanguageTag("pl"));
        alfabet.setStrength(Collator.SECONDARY);
        return alfabet;
    }
}
