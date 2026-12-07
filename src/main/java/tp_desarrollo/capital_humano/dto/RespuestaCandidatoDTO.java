package tp_desarrollo.capital_humano.dto;

import java.time.LocalDateTime;

public record RespuestaCandidatoDTO(
        String idCuestionario,
        Integer nroBloque,
        PreguntaDTO pregunta,
        LocalDateTime fechaHoraRespuesta,
        OpcionRespuestaDTO respuesta
) {}
