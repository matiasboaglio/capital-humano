package tp_desarrollo.capital_humano.dto;

public record CandidatoResumenDTO(
        String idCandidato,
        String apellido,
        String nombre,
        String tipoDocumento,
        String numeroDNI
) {}