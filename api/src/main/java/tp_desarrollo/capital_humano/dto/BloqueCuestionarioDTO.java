package tp_desarrollo.capital_humano.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record BloqueCuestionarioDTO(
        String idCuestionario,
        Integer nroBloque,
        boolean completado,
        LocalDateTime fechaCompletado,
        Set<RespuestaCandidatoDTO> respuestaCandidatos
) {}
