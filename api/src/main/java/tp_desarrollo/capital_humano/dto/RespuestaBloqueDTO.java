package tp_desarrollo.capital_humano.dto;

import java.util.Map;

public record RespuestaBloqueDTO(
    Integer nroBloque,
    Map<String,String> respuestas
) {}
