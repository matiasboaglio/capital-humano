package tp_desarrollo.capital_humano.dto;

import java.util.List;

public record PreguntaCuestionarioDTO(
    String idPregunta,
    String enunciado,
    List<OpcionCuestionarioDTO> opciones
) {}
