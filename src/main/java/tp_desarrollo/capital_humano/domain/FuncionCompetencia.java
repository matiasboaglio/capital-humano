package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
@Entity
@Table(name = "funcion_competencia")
@IdClass(FuncionCompetenciaId.class)
@Getter @Setter
public class FuncionCompetencia {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_funcion")
    private Funcion funcion;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    @Column(name = "ponderacion",precision = 5, scale = 2)
    private BigDecimal ponderacion;

    @Column(name = "puntaje_minimo", precision = 5, scale = 2)
    private BigDecimal puntajeMinimo;

}
