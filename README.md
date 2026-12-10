# Co ugotuję?

REST API do wyszukiwania dań, które można przygotować z dostępnych składników. Jeśli do przepisu brakuje tylko jednego produktu, w wyniku pojawia się jego nazwa.

## Przykład wyszukiwania

W żądaniu `POST /api/przepisy/szukaj` należy podać identyfikatory dostępnych składników. Poniżej wynik dla makaronu, czosnku i oliwy.

![Makaron z czosnkiem jest gotowy do przygotowania. Do makaronu z tuńczykiem brakuje tuńczyka.](docs/wynik-wyszukiwania.png)

## Mapper obiektowo-relacyjny (Hibernate)

W klasie [`Przepis`](src/main/java/pl/cougotuje/model/Przepis.java#L29-L33) adnotacje `@ManyToMany` i `@JoinTable` opisują powiązanie przepisu ze składnikami. Gdy metoda [`dodajPrzepis`](src/main/java/pl/cougotuje/SerwisKuchni.java#L50-L55) wywołuje `przepisy.save(przepis)`, Hibernate zapisuje przepis w tabeli `przepis` w bazie H2. Dla każdego wybranego składnika dodaje do tabeli `przepis_skladnik` parę identyfikatorów `przepis_id` i `skladnik_id`.
