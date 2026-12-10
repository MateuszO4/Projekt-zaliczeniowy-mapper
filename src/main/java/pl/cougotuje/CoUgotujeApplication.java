package pl.cougotuje;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Co ugotuję?", version = "1.0",
        description = "Wybierz ID z listy składników i sprawdź, co możesz przygotować."))
public class CoUgotujeApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoUgotujeApplication.class, args);
    }
}
