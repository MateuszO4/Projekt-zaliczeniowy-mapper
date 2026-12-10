package pl.cougotuje;

import jakarta.persistence.EntityManagerFactory;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import pl.cougotuje.repozytorium.PrzepisRepository;
import pl.cougotuje.repozytorium.SkladnikRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class KuchniaApiTest {
    @LocalServerPort int port;
    @Autowired ObjectMapper json;
    @Autowired PrzepisRepository przepisy;
    @Autowired SkladnikRepository skladniki;
    @Autowired JdbcTemplate baza;
    @Autowired EntityManagerFactory encje;
    private final HttpClient klient = HttpClient.newHttpClient();

    @BeforeEach
    void wyczyscBazeTestowa() {
        przepisy.deleteAll();
        skladniki.deleteAll();
    }

    @Test
    void zapisujePowiazaniaIObliczaZeroJedenLubDwaBraki() throws Exception {
        long ryz = skladnik("ryż");
        long fasola = skladnik("fasola");
        long pieprz = skladnik("pieprz");
        long id = przepis("Ryż z fasolą", ryz, fasola, ryz);

        JsonNode szczegoly = get("/przepisy/" + id, 200);
        assertThat(szczegoly.get("nazwa").asString()).isEqualTo("Ryż z fasolą");
        assertThat(szczegoly.get("instrukcja").asString()).isEqualTo("Wymieszaj składniki.");
        assertThat(nazwy(szczegoly.get("skladniki"))).containsExactly("fasola", "ryż");
        assertThat(baza.queryForList(
                "select skladnik_id from przepis_skladnik where przepis_id = ?", Long.class, id))
                .containsExactlyInAnyOrder(ryz, fasola);

        JsonNode wszystkie = szukaj(ryz, fasola, pieprz, ryz);
        assertThat(nazwy(wszystkie.get("gotowe"))).containsExactly("Ryż z fasolą");
        assertThat(wszystkie.at("/gotowe/0/id").asLong()).isEqualTo(id);
        assertThat(wszystkie.get("brakujeJednego").size()).isZero();

        JsonNode jeden = szukaj(fasola, fasola);
        assertThat(jeden.get("gotowe").size()).isZero();
        assertThat(nazwy(jeden.get("brakujeJednego"))).containsExactly("Ryż z fasolą");
        assertThat(jeden.at("/brakujeJednego/0/id").asLong()).isEqualTo(id);
        assertThat(jeden.at("/brakujeJednego/0/brakujacySkladnik").asString()).isEqualTo("ryż");

        JsonNode dwa = szukaj(pieprz);
        assertThat(dwa).isEqualTo(json.readTree("""
                {"gotowe":[],"brakujeJednego":[]}
                """));
    }

    @Test
    void pustaKuchniaPokazujePrzepisJednoskladnikowy() throws Exception {
        long jablko = skladnik("jabłko");
        przepis("Pieczone jabłko", jablko);
        JsonNode wynik = szukaj();
        assertThat(wynik.get("gotowe").size()).isZero();
        assertThat(wynik.at("/brakujeJednego/0/brakujacySkladnik").asString()).isEqualTo("jabłko");
    }

    @Test
    void obieListySaPosortowaneWedlugPolskiegoAlfabetu() throws Exception {
        long sol = skladnik("sól");
        long woda = skladnik("woda");
        przepis("Łódeczki", sol);
        przepis("Leczo", sol);
        przepis("Żurek", sol, woda);
        przepis("Zupa", sol, woda);
        JsonNode wynik = szukaj(sol);
        assertThat(nazwy(wynik.get("gotowe"))).containsExactly("Leczo", "Łódeczki");
        assertThat(nazwy(wynik.get("brakujeJednego"))).containsExactly("Zupa", "Żurek");
    }

    @Test
    void skladnikiSaPosortowaneANazwaJestUnikalna() throws Exception {
        long tunczyk = skladnik("tuńczyk");
        skladnik("cukier");
        JsonNode blad = post("/skladniki", Map.of("nazwa", " TUŃCZYK "), 409);
        assertThat(blad.get("komunikat").asString()).contains("już istnieje");
        JsonNode lista = get("/skladniki", 200);
        assertThat(nazwy(lista)).containsExactly("cukier", "tuńczyk");
        assertThat(lista.at("/1/id").asLong()).isEqualTo(tunczyk);
    }

    @Test
    void nieznaneIdSkladnikaOdrzucaCaleZadanie() throws Exception {
        long mleko = skladnik("mleko");
        long nieznane = Long.MAX_VALUE;
        JsonNode blad = post("/przepisy", Map.of("nazwa", "Test", "instrukcja", "Gotuj.",
                "skladnikIds", List.of(mleko, nieznane)), 400);
        assertThat(blad.get("komunikat").asString()).contains(Long.toString(nieznane));
        assertThat(przepisy.count()).isZero();
        post("/przepisy/szukaj", Map.of("dostepneSkladnikIds", List.of(mleko, nieznane)), 400);
        get("/przepisy/" + nieznane, 404);
    }

    @Test
    void zapisPrzepisuOdrzucaUlamkoweIdSkladnika() throws Exception {
        long ryz = skladnik("ryż");
        JsonNode blad = post("/przepisy", Map.of("nazwa", "Ryż", "instrukcja", "Ugotuj ryż.",
                "skladnikIds", List.of(ryz + 0.9)), 400);

        assertThat(blad.get("komunikat").asString()).contains("liczbą całkowitą");
        assertThat(przepisy.count()).isZero();
    }

    @Test
    void szukanieOdrzucaUlamkoweIdSkladnika() throws Exception {
        long ryz = skladnik("ryż");
        przepis("Ryż", ryz);
        JsonNode blad = post("/przepisy/szukaj", Map.of("dostepneSkladnikIds", List.of(ryz + 0.9)), 400);

        assertThat(blad.get("komunikat").asString()).contains("liczbą całkowitą");
    }

    @Test
    void zwraca400DlaPustychPolNullILiczbNiedodatnich() throws Exception {
        for (String dane : List.of("null", "{}", "{\"nazwa\":null}", "{\"nazwa\":\"  \"}")) {
            assertThat(wyslij("/skladniki", dane, 400).get("komunikat").asString()).isNotBlank();
        }
        for (String ids : List.of("null", "[]", "[null]", "[0]")) {
            wyslij("/przepisy", """
                    {"nazwa":"Kasza","instrukcja":"Ugotuj.","skladnikIds":%s}
                    """.formatted(ids), 400);
        }
        long kasza = skladnik("kasza");
        post("/przepisy", Map.of("nazwa", " ", "instrukcja", "Gotuj.", "skladnikIds", List.of(kasza)), 400);
        post("/przepisy", Map.of("nazwa", "Kasza", "instrukcja", "", "skladnikIds", List.of(kasza)), 400);
        for (String ids : List.of("null", "[null]", "[-1]")) {
            wyslij("/przepisy/szukaj", "{\"dostepneSkladnikIds\":" + ids + "}", 400);
        }
    }

    @Test
    void pobieraWielePrzepisowBezDodatkowegoZapytaniaNaKazdyPrzepis() throws Exception {
        long produkt = skladnik("ziemniak");
        for (String nazwa : List.of("Purée", "Talarki", "Frytki")) {
            przepis(nazwa, produkt);
        }
        Statistics statystyki = encje.unwrap(SessionFactory.class).getStatistics();
        statystyki.setStatisticsEnabled(true);
        try {
            statystyki.clear();
            assertThat(szukaj(produkt).get("gotowe").size()).isEqualTo(3);
            // Jedno zapytanie sprawdza ID kuchni, drugie pobiera przepisy wraz ze składnikami.
            assertThat(statystyki.getPrepareStatementCount()).isEqualTo(2);
        } finally {
            statystyki.setStatisticsEnabled(false);
        }
    }

    private long skladnik(String nazwa) throws Exception {
        return post("/skladniki", Map.of("nazwa", nazwa), 201).get("id").asLong();
    }

    private long przepis(String nazwa, Long... ids) throws Exception {
        return post("/przepisy", Map.of("nazwa", nazwa, "instrukcja", "Wymieszaj składniki.",
                "skladnikIds", List.of(ids)), 201).get("id").asLong();
    }

    private JsonNode szukaj(Long... ids) throws Exception {
        return post("/przepisy/szukaj", Map.of("dostepneSkladnikIds", List.of(ids)), 200);
    }

    private List<String> nazwy(JsonNode lista) {
        List<String> nazwy = new ArrayList<>();
        lista.forEach(element -> nazwy.add(element.get("nazwa").asString()));
        return nazwy;
    }

    private JsonNode post(String sciezka, Object dane, int status) throws Exception {
        return wyslij(sciezka, json.writeValueAsString(dane), status);
    }

    private JsonNode get(String sciezka, int status) throws Exception {
        return wyslij(sciezka, null, status);
    }

    private JsonNode wyslij(String sciezka, String tresc, int status) throws Exception {
        HttpRequest.Builder zadanie = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api" + sciezka));
        if (tresc != null) {
            zadanie.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(tresc));
        }
        HttpResponse<String> odpowiedz = klient.send(zadanie.build(), HttpResponse.BodyHandlers.ofString());
        assertThat(odpowiedz.statusCode()).as("%s: %s", sciezka, odpowiedz.body()).isEqualTo(status);
        return json.readTree(odpowiedz.body());
    }
}
