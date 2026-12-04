package tp_desarrollo.capital_humano.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;

@Entity
@Table (name = "factor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter @Setter
public class Factor {
    @Id
    @Column (name = "id_factor")
    private String idFactor;

    @Column (name = "nombre", nullable = false, length = 160)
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
