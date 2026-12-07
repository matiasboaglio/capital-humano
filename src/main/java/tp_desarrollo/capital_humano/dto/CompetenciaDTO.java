package tp_desarrollo.capital_humano.dto;

import tp_desarrollo.capital_humano.domain.Factor;
import tp_desarrollo.capital_humano.domain.FuncionCompetencia;

import java.util.Set;

public record CompetenciaDTO(
        String idCompetencia,
        String nombre,
        String descripcion,
        Set<FactorDTO> factores,
        Set<FuncionCompetenciaDTO> funciones,
        String tipo,
        String detalles
) {}
