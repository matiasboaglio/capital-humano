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
        String codigo,
        boolean eliminado) {
    public CompetenciaDTO(String idCompetencia, String nombre, String descripcion, Set<String> idFactores, Set<FuncionCompetenciaDTO> funciones, String tipo, String detalles, String codigo) { this(idCompetencia,nombre,descripcion,idFactores,funciones,tipo,detalles,codigo,false); }
}
