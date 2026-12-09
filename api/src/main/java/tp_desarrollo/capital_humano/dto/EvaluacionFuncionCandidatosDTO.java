package tp_desarrollo.capital_humano.dto;

import java.util.Set;

public record EvaluacionFuncionCandidatosDTO(
    String idFuncion,
    Set<String> idCandidatos
) {}
