package tp_desarrollo.capital_humano.dto;

import java.time.LocalDate;

public record EvaluacionResumenDTO(
    String idEvaluacion,
    LocalDate fechaVencimiento,
    long cantidadCandidatos,
    long cantidadCompletos,
    String primerCandidato
){}