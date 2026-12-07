package tp_desarrollo.capital_humano.patrones;

import tp_desarrollo.capital_humano.enums.TipoModificacion;
import java.time.LocalDateTime;

public record EventoAuditoria(
        String nombreEntidad,
        String idEntidadAfectada,
        TipoModificacion accion,
        String descripcion,
        String idConsultor,
        LocalDateTime fechaHora
) {}