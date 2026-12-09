package tp_desarrollo.capital_humano.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.OpcionCuestionarioDTO;

/** Conserva las opciones y sus puntajes al generar la evaluación. No se exponen puntajes al candidato. */
public final class ModeloPregunta {
    
    private ModeloPregunta() {}
    
    public static String copiar(Pregunta p) {
        return p.getOpcionesRespuesta()
            .stream()
            .filter(o -> !o.isEliminado())
            .sorted(Comparator.comparing(OpcionRespuesta::getOrden))
            .map(o -> o.getIdOpcionRespuesta() + ";" + o.getOrden() + ";" + o.getPuntaje().toPlainString() + ";" + Base64.getEncoder().encodeToString(o.getDescripcion().getBytes(StandardCharsets.UTF_8)))
            .collect(java.util.stream.Collectors.joining("\n"));
    }
    
    public static List<OpcionCuestionarioDTO> opciones(RespuestaCandidato r) {
        return r.getOpcionesModelo()
            .lines()
            .map(l -> l.split(";", 4))
            .map(a -> new OpcionCuestionarioDTO(a[0], new String(Base64.getDecoder().decode(a[3]), StandardCharsets.UTF_8), Integer.parseInt(a[1])))
            .toList();
    }
    
    public static BigDecimal puntaje(RespuestaCandidato r, String id) {
        return r.getOpcionesModelo()
            .lines()
            .map(l -> l.split(";", 4))
            .filter(a -> a[0].equals(id))
            .map(a -> new BigDecimal(a[2]))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Opción no pertenece a la pregunta"));
    }
}
