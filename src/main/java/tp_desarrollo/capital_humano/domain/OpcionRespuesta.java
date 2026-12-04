package tp_desarrollo.capital_humano.domain;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class OpcionRespuesta {
    @Getter
    @Setter

    private String idOpcionRespuesta;
    private String nombre;
    private String descripcion;
    private BigDecimal puntaje;
    private Integer orden;
    private boolean eliminado;

}
