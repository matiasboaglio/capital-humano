package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.Set;
import jakarta.persistence.*;

@Entity
@Table(name = "pregunta")
@NoArgsConstructor
@Getter @Setter
public class Pregunta {
    @Id
    @Column (name = "id_pregunta")
    private String idPregunta;

    @Column (name = "nombre", nullable = false, length = 160)
    private String nombre;

    @Column (name = "enunciado", columnDefinition = "TEXT")
    private String enunciado;

    @Column (name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column (name = "eliminado", nullable = false)
    private boolean eliminado;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    private Set<OpcionRespuesta> opcionesRespuesta;
}
