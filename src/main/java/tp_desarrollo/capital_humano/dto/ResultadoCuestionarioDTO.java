package tp_desarrollo.capital_humano.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResultadoCuestionarioDTO(
        CuestionarioDTO cuestionario,
        BigDecimal puntajeObtenido,
        BigDecimal puntajeRequerido,
        LocalDateTime fechaHoraCalculo
) {}
