
package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import tp_desarrollo.capital_humano.enums.EstadoRespuesta;

@Entity
@Table(
        name = "respuesta_candidato",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "id_cuestionario",
                                "nro_bloque",
                                "id_pregunta"
                        }
                )
        }
)
@Getter @Setter
public class RespuestaCandidato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_respuesta")
    private LocalDate fechaRespuesta;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_respuesta")
    private EstadoRespuesta estadoRespuesta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pregunta")
    private Pregunta pregunta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_opcion_respuesta")
    private OpcionRespuesta respuesta;
}
