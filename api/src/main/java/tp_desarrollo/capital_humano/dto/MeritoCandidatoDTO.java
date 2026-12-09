package tp_desarrollo.capital_humano.dto;

import java.math.BigDecimal;
import java.time.*;

public record MeritoCandidatoDTO(
    String idEvaluacion,
    String idCandidato,
    String tipoDocumento,
    String numeroDocumento,
    String apellido,
    String nombre,
    String estado,
    BigDecimal puntaje,
    String grupo,
    LocalDate inicio,
    LocalDateTime fin,
    LocalDate ultimoIngreso,
    Integer accesos
) {}
