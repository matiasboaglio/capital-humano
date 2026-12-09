package tp_desarrollo.capital_humano.dto;

import java.time.LocalDate;
import java.util.List;

public record FuncionDTO(
        String idFuncion,
        String nombre,
        String empresa,
        LocalDate fechaFinalizacion,
        String descripcion,
        List<FuncionCompetenciaDTO> competencias,
        boolean eliminado,
        String codigo
) { }
