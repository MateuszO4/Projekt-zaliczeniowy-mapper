package pl.cougotuje;

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.cougotuje.api.Dto;
import pl.cougotuje.repozytorium.PrzepisRepository;

@Component
@ConditionalOnProperty(name = "kuchnia.dane-przykladowe", havingValue = "true", matchIfMissing = true)
public class DanePrzykladowe implements CommandLineRunner {
    private final PrzepisRepository przepisy;
    private final SerwisKuchni kuchnia;

    public DanePrzykladowe(PrzepisRepository przepisy, SerwisKuchni kuchnia) {
        this.przepisy = przepisy;
        this.kuchnia = kuchnia;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (przepisy.count() > 0) {
            return;
        }
        long makaron = dodaj("makaron");
        long czosnek = dodaj("czosnek");
        long oliwa = dodaj("oliwa");
        long tunczyk = dodaj("tuńczyk");
        long platki = dodaj("płatki owsiane");
        long mleko = dodaj("mleko");

        kuchnia.dodajPrzepis(new Dto.NowyPrzepis("Makaron z czosnkiem",
                "Ugotuj makaron. Podsmaż posiekany czosnek na oliwie i wymieszaj z makaronem.",
                List.of(makaron, czosnek, oliwa)));
        kuchnia.dodajPrzepis(new Dto.NowyPrzepis("Makaron z tuńczykiem",
                "Ugotuj makaron. Na oliwie podsmaż czosnek, dodaj tuńczyka i połącz z makaronem.",
                List.of(makaron, czosnek, oliwa, tunczyk)));
        kuchnia.dodajPrzepis(new Dto.NowyPrzepis("Owsianka na mleku",
                "Wsyp płatki do mleka. Gotuj na małym ogniu, mieszając, aż owsianka zgęstnieje.",
                List.of(platki, mleko)));
    }

    private long dodaj(String nazwa) {
        return kuchnia.dodajSkladnik(new Dto.NowySkladnik(nazwa)).id();
    }
}
