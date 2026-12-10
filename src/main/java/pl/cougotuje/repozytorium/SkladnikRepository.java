package pl.cougotuje.repozytorium;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.cougotuje.model.Skladnik;

public interface SkladnikRepository extends JpaRepository<Skladnik, Long> {
}
