package tp_desarrollo.capital_humano.dto;

import java.math.BigDecimal;

public record OpcionRespuestaDTO(
        String idOpcionRespuesta,
        String nombre,
        String descripcion,
        BigDecimal puntaje,
        Integer orden,
        boolean eliminado, String descripcionGrupo) {
    public OpcionRespuestaDTO(String idOpcionRespuesta, String nombre, String descripcion, BigDecimal puntaje, Integer orden) { this(idOpcionRespuesta,nombre,descripcion,puntaje,orden,false,null); }
}