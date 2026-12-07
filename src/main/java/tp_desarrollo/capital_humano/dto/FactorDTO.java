package tp_desarrollo.capital_humano.dto;

public record FactorDTO(
        String idFactor,
        String nombre,
        String descripcion,
        int nroOrden,
        boolean eliminado,
        String idCompetencia,
        String nombreCompetencia
) {}