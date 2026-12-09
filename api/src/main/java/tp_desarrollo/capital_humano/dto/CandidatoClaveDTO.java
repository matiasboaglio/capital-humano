package tp_desarrollo.capital_humano.dto;

import tp_desarrollo.capital_humano.enums.TipoDocumento;

public record CandidatoClaveDTO(
        String idCandidato,
        String apellido,
        String nombre,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String claveIngreso
) {}
