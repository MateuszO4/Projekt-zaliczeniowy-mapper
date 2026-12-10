package pl.cougotuje.repozytorium;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.cougotuje.model.Przepis;

public interface PrzepisRepository extends JpaRepository<Przepis, Long> {
    @Query("select distinct p from Przepis p join fetch p.skladniki")
    List<Przepis> pobierzZeSkladnikami();
}
