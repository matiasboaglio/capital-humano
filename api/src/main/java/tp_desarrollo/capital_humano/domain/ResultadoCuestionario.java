package tp_desarrollo.capital_humano.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table (name = "resultado_cuestionario")
@Getter @Setter
public class ResultadoCuestionario {
    @Id
    @Column(name = "id_cuestionario")
    private String idCuestionario;

    @jakarta.persistence.MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuestionario", nullable = false)
    private Cuestionario cuestionario;

    @Column (name = "puntaje_obtenido")
    private BigDecimal puntajeObtenido;

    @Column (name = "puntaje_requerido")
    private BigDecimal puntajeRequerido;

    @Column (name = "fecha_calculo")
    private LocalDateTime fechaHoraCalculo;

    @Column(name = "cumple_minimos", nullable = false)
    private boolean cumpleMinimos;
    @Column(name = "detalle_puntajes", columnDefinition = "TEXT")
    private String detallePuntajes;
}
