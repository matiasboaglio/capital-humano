package tp_desarrollo.capital_humano.dto;

import java.util.List;

public record EvaluacionResultadoDTO(
    String idEvaluacion,
    String nombreFuncion,
    List<CandidatoClaveDTO> candidatos
) {}
