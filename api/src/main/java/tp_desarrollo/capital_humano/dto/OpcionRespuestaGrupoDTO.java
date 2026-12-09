package tp_desarrollo.capital_humano.dto;

import java.util.List;
public record OpcionRespuestaGrupoDTO(
        String nombre,
        String descripcion,
        List<OpcionRespuestaOrdenDescripcionDTO> opciones
){}
