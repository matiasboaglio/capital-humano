package tp_desarrollo.capital_humano.dto;

import java.math.BigDecimal;
public record OpcionRespuestaIdPuntajeDTO(
        String idOpcionRespuesta,
        BigDecimal puntaje
){}