package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity
@Table (name = "factor")
@Getter @Setter
public class Factor {
    @Id
    @IdPrefijado(prefijo = "FA", secuencia = "seq_factor")
    @Column (name = "id_factor")
    private String idFactor;

    @Column(name = "codigo", nullable = false, unique = true)
    private String codigo;

    @Column (name = "nombre")
    private String nombre;

    @Column (name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column (name = "nro_orden", nullable = false)
    private int nroOrden;

    @Column (name = "eliminado", nullable = false)
    private boolean eliminado;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "id_competencia", nullable = false)
    private Competencia competencia;

    @OneToMany (mappedBy = "factor")
    private Set<Pregunta> preguntas = new HashSet<>();
}
