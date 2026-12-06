package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity
@Table(name = "pregunta")
@NoArgsConstructor
@Getter @Setter
public class Pregunta {
    @Id
    @IdPrefijado(prefijo = "PR", secuencia = "seq_pregunta")
    @Column (name = "id_pregunta")
    private String idPregunta;

    @Column (name = "nombre")
    private String nombre;

    @Column (name = "enunciado", columnDefinition = "TEXT")
    private String enunciado;

    @Column (name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column (name = "eliminado", nullable = false)
    private boolean eliminado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_factor", nullable = false)
    private Factor factor;

    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "id_pregunta", nullable = false)
    private Set<OpcionRespuesta> opcionesRespuesta = new HashSet<>();
}
