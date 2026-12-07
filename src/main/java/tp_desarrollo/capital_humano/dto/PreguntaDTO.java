package tp_desarrollo.capital_humano.dto;

import java.util.Set;

public record PreguntaDTO(
    String idPregunta,
    String nombre,
    String enunciado,
    String descripcion,
    boolean eliminado,
    String idCompetencia,
    String nombreCompetencia,
    String idFactor,
    String nombreFactor,
    Set<OpcionRespuestaDTO> opcionesRespuesta
) {}
