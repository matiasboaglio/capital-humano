package tp_desarrollo.capital_humano.dto;

import java.util.List;

public record CuestionarioActualDTO(
    String idCuestionario,
    String estado,
    Integer nroBloque,
    int totalBloques,
    List<PreguntaCuestionarioDTO> preguntas,
    String mensaje
) {}
