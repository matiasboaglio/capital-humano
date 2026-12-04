package tp_desarrollo.capital_humano.domain;

import java.math.BigDecimal;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter 
public class ResultadoCuestionario {
    private String idCuestionario;
    private BigDecimal puntajeObtenido;
    private BigDecimal puntajeRequerido;
    private Date fechaCalculo;
}
