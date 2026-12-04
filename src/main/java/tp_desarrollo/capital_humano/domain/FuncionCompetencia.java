package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class FuncionCompetencia {
    private BigDecimal ponderacion;
    private BigDecimal puntajeMinimo;
    private Funcion funcion;
    private Competencia competencia;
}
