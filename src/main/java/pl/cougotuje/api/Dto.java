package pl.cougotuje.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Locale;

public final class Dto {
    private Dto() {
    }

    public record NowySkladnik(
            @NotBlank(message = "Podaj nazwę składnika.")
            @Size(max = 100, message = "Nazwa składnika może mieć do 100 znaków.") String nazwa) {
        public NowySkladnik {
            if (nazwa != null) {
                nazwa = nazwa.strip().toLowerCase(Locale.ROOT);
            }
        }
    }

    public record NowyPrzepis(
            @NotBlank(message = "Podaj nazwę przepisu.")
            @Size(max = 150, message = "Nazwa przepisu może mieć do 150 znaków.") String nazwa,
            @NotBlank(message = "Podaj instrukcję przygotowania.")
            @Size(max = 2000, message = "Instrukcja może mieć do 2000 znaków.") String instrukcja,
            @NotEmpty(message = "Wybierz co najmniej jeden składnik.")
            List<@NotNull(message = "ID składnika nie może być puste.")
                 @Positive(message = "ID składnika musi być dodatnie.") Long> skladnikIds) {
    }

    public record Zapytanie(
            @NotNull(message = "Podaj listę dostępnych ID. Pusta lista oznacza pustą kuchnię.")
            List<@NotNull(message = "ID składnika nie może być puste.")
                 @Positive(message = "ID składnika musi być dodatnie.") Long> dostepneSkladnikIds) {
    }

    public record SkladnikInfo(long id, String nazwa) {}
    public record UtworzonyPrzepis(long id) {}
    public record SzczegolyPrzepisu(long id, String nazwa, String instrukcja, List<SkladnikInfo> skladniki) {}
    public record GotoweDanie(long id, String nazwa) {}
    public record NiepelneDanie(long id, String nazwa, String brakujacySkladnik) {}
    public record Wynik(List<GotoweDanie> gotowe, List<NiepelneDanie> brakujeJednego) {}
    public record Blad(String komunikat) {}
}
