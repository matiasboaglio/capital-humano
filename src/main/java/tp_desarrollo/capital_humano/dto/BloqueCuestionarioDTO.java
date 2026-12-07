package tp_desarrollo.capital_humano.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record BloqueCuestionarioDTO(
        CuestionarioDTO cuestionario,
        Integer nroBloque,
        boolean completado,
        LocalDateTime fechaCompletado,
        Set<RespuestaCandidatoDTO> respuestaCandidatos
) {}
