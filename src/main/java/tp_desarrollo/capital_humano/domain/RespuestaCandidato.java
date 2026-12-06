package tp_desarrollo.capital_humano.domain;

import tp_desarrollo.capital_humano.idclass.RespuestaCandidatoId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "respuesta_candidato")
@IdClass(RespuestaCandidatoId.class)
@Getter
@Setter
public class RespuestaCandidato {
    @Id
    @Column(name = "id_cuestionario")
    private String idCuestionario;

    @Id
    @Column(name = "nro_bloque")
    private Integer nroBloque;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pregunta", nullable = false)
    private Pregunta pregunta;

    @Column (name = "fecha_hora_respuesta")
    private LocalDateTime fechaHoraRespuesta;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_opcion_respuesta", nullable = true)
    private OpcionRespuesta respuesta;
}