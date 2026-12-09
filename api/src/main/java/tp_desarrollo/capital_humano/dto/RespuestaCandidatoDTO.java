package tp_desarrollo.capital_humano.dto;

import java.time.LocalDateTime;

public record RespuestaCandidatoDTO(
        String idCuestionario,
        Integer nroBloque,
        String idPregunta,
        LocalDateTime fechaHoraRespuesta,
        String idOpcionRespuesta
) {}
