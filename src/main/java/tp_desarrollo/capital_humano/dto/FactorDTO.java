package tp_desarrollo.capital_humano.dto;

import org.springframework.expression.spel.ast.BooleanLiteral;

public record FactorDTO(
        String idFactor,
        String nombre,
        String descripcion,
        int nroOrden,
        boolean eliminado,
        String idCompetencia,
        String nombreCompetencia
) {
}
