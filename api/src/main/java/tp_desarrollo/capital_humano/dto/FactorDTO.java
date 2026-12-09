package tp_desarrollo.capital_humano.dto;

import java.util.Set;

public record FactorDTO(
        String idFactor,
        String nombre,
        String descripcion,
        int nroOrden,
        String idCompetencia,
        String nombreCompetencia,
        Set<String> idPreguntas,
        String codigo,
        boolean eliminado) {
    public FactorDTO(String idFactor, String nombre, String descripcion, int nroOrden, String idCompetencia, String nombreCompetencia, Set<String> idPreguntas, String codigo)
    { this(idFactor,nombre,descripcion,nroOrden,idCompetencia,nombreCompetencia,idPreguntas,codigo,false); }
}
