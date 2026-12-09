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

    @Column(name = "orden_pregunta", nullable = false)
    private int ordenPregunta;
    @Column(name = "enunciado_modelo", columnDefinition = "TEXT")
    private String enunciadoModelo;
    @Column(name = "opciones_modelo", columnDefinition = "TEXT")
    private String opcionesModelo;
    @Column(name = "id_factor_modelo")
    private String idFactorModelo;
    @Column(name = "id_competencia_modelo")
    private String idCompetenciaModelo;
    @Column(name = "minimo_modelo")
    private java.math.BigDecimal minimoModelo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({@JoinColumn(name = "id_cuestionario", referencedColumnName = "id_cuestionario", insertable = false, updatable = false), @JoinColumn(name = "nro_bloque", referencedColumnName = "nro_bloque", insertable = false, updatable = false)})
    private BloqueCuestionario bloque;
}
