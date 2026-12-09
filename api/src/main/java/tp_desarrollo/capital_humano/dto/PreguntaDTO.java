package tp_desarrollo.capital_humano.dto;

import java.util.Set;

public record PreguntaDTO(
        String idPregunta,
        String nombre,
        String enunciado,
        String descripcion,
        String idFactor,
        Set<String> idOpcionesRespuesta,
        boolean eliminado) {
    public PreguntaDTO(String idPregunta, String nombre, String enunciado, String descripcion, String idFactor, Set<String> idOpcionesRespuesta) { this(idPregunta,nombre,enunciado,descripcion,idFactor,idOpcionesRespuesta,false); }
}
