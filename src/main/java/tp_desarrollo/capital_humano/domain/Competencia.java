package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
@Entity
@Table(name = "competencia")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter @Setter
public abstract class Competencia {
    @Id
    @Column(name = "id_competencia")
    private String idCompetencia;
    private String nombre;
    private String descripcion;

    @OneToMany(mappedBy = "competencia", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Factor> factores = new HashSet<>();

    @OneToMany(mappedBy = "competencia")
    private Set<FuncionCompetencia> funciones = new HashSet<>();
}
