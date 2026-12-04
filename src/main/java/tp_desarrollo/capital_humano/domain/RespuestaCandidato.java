package tp_desarrollo.capital_humano.domain;

import tp_desarrollo.capital_humano.enums.EstadoRespuesta;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter @Setter
public class RespuestaCandidato {
    private LocalDate fechaRespuesta;
    private EstadoRespuesta estadoRespuesta;
    private Pregunta pregunta;
    private OpcionRespuesta respuesta;
}
