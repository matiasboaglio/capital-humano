package tp_desarrollo.capital_humano.patrones;

import java.util.List;
import tp_desarrollo.capital_humano.dto.PreguntaGeneradaIADTO;

// Interfaz Target del patrón Adapter.

public interface GeneradorPreguntas {
    PreguntaGeneradaIADTO generar(
        String competencia,
        String descripcionCompetencia,
        String factor,
        String descripcionFactor,
        List<String> gruposOpcionesRespuesta
    );
}