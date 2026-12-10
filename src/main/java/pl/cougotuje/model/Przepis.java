package pl.cougotuje.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "przepis")
public class Przepis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nazwa;

    @Column(nullable = false, length = 2000)
    private String instrukcja;

    @ManyToMany
    @JoinTable(name = "przepis_skladnik",
            joinColumns = @JoinColumn(name = "przepis_id"),
            inverseJoinColumns = @JoinColumn(name = "skladnik_id"))
    private Set<Skladnik> skladniki = new LinkedHashSet<>();

    protected Przepis() {
    }

    public Przepis(String nazwa, String instrukcja, Collection<Skladnik> skladniki) {
        this.nazwa = nazwa;
        this.instrukcja = instrukcja;
        this.skladniki.addAll(skladniki);
    }

    public Long getId() {
        return id;
    }

    public String getNazwa() {
        return nazwa;
    }

    public String getInstrukcja() {
        return instrukcja;
    }

    public Set<Skladnik> getSkladniki() {
        return skladniki;
    }
}
