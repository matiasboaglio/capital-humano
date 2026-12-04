package tp_desarrollo.capital_humano.domain;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;


public class Pregunta {

    @Getter
    @Setter
    private String idPregunta;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private boolean eliminado;
    private Set<OpcionRespuesta> opcionesRespuesta;
}
