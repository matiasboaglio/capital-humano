package tp_desarrollo.capital_humano.dto;

import tp_desarrollo.capital_humano.domain.EstadoCuestionario;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public record CuestionarioDTO(
        String idCuestionario,
        String claveCuestionario,
        Integer preguntasPorBloque,
        Integer preguntasPorFactor,
        Integer tiempoLimite,
        LocalDate fechaInicio,
        LocalTime horaInicio,
        LocalDate fechaFin,
        LocalDate fechaEstado,
        Integer cantidadAccesos,
        LocalDate ultimoIngreso,
        String idEvaluacion,
        String idCandidato,
        EstadoCuestionario estado,
        String idFuncion,
        ResultadoCuestionarioDTO resultadoCuestionario,
        Set<BloqueCuestionarioDTO> bloques
) {}
