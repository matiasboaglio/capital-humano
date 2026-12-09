package tp_desarrollo.capital_humano.dto;

import java.util.List;

public record PreguntaPonderacionesDTO(
        PreguntaDTO pregunta,
        List<OpcionRespuestaIdPuntajeDTO> ponderaciones
){}
