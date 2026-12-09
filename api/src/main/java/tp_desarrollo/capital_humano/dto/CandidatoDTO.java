package tp_desarrollo.capital_humano.dto;

import tp_desarrollo.capital_humano.enums.TipoDocumento;
import tp_desarrollo.capital_humano.enums.TipoGenero;

import java.time.LocalDate;

public record CandidatoDTO(
        String idCandidato,
        String nombre,
        String apellido,
        LocalDate fechaNacimiento,
        TipoGenero genero,
        String nacionalidad,
        String email,
        String escolaridad,
        boolean eliminado,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String telefono,
        String nroCandidato
) {}
