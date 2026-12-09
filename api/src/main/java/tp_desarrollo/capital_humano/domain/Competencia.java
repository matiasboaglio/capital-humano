package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity
@Table(name = "competencia")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter @Setter
public abstract class Competencia {
    @Id
    @IdPrefijado(prefijo = "CO", secuencia = "seq_competencia")
    @Column(name = "id_competencia")
    private String idCompetencia;

    @Column(name = "codigo", nullable = false, unique = true)
    private String codigo;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column (name = "eliminado", nullable = false)
    private boolean eliminado;

    @OneToMany(mappedBy = "competencia", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Factor> factores = new HashSet<>();

    @OneToMany(mappedBy = "competencia", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<FuncionCompetencia> funciones = new HashSet<>();
}
