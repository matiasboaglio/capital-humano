package tp_desarrollo.capital_humano.dto;

import java.util.Set;

public record FactorDTO(
        String idFactor,
        String nombre,
        String descripcion,
        int nroOrden,
        String idCompetencia,
        String nombreCompetencia,
        Set<String> idPreguntas
) {}