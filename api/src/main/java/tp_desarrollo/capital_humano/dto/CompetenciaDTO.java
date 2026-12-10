package tp_desarrollo.capital_humano.dto;

import java.util.Set;

public record CompetenciaDTO(
        String idCompetencia,
        String nombre,
        String descripcion,
        Set<String> idFactores,
        Set<FuncionCompetenciaDTO> funciones,
        String tipo,
        String detalles,
        boolean eliminado) {
    public CompetenciaDTO(String idCompetencia, String nombre, String descripcion, Set<String> idFactores, Set<FuncionCompetenciaDTO> funciones, String tipo, String detalles) { this(idCompetencia,nombre,descripcion,idFactores,funciones,tipo,detalles,false);
    }
}
