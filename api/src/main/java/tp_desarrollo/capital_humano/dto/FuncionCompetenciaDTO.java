package tp_desarrollo.capital_humano.dto;

import java.math.BigDecimal;

public record FuncionCompetenciaDTO(
        String idFuncion,
        String idCompetencia,
        BigDecimal ponderacion
) {}
