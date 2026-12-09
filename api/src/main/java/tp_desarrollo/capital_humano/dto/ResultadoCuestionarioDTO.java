package tp_desarrollo.capital_humano.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResultadoCuestionarioDTO(
        String idCuestionario,
        BigDecimal puntajeObtenido,
        BigDecimal puntajeRequerido,
        LocalDateTime fechaHoraCalculo
) {}
