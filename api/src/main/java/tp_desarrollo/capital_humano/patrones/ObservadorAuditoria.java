package tp_desarrollo.capital_humano.patrones;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tp_desarrollo.capital_humano.domain.Consultor;
import tp_desarrollo.capital_humano.domain.RegistroAuditoria;
import tp_desarrollo.capital_humano.service.GestorAcceso;
import tp_desarrollo.capital_humano.repository.RegistroAuditoriaDAO;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ObservadorAuditoria implements Observer {

    private final RegistroAuditoriaDAO registroAuditoriaDAO;
    private final GestorAcceso gestorAcceso;

    @Override
    @Transactional
    public void update(EventoAuditoria e) {
        if (e == null || e.idConsultor() == null) {
            return;
        }

        Consultor consultor = gestorAcceso.buscarConsultor(e.idConsultor().trim().toUpperCase(java.util.Locale.ROOT));

        RegistroAuditoria registro = new RegistroAuditoria();
        registro.setIdEntidadAfectada(e.idEntidadAfectada());
        registro.setNombreEntidadAfectada(e.nombreEntidad() + ": " + e.descripcion());
        registro.setDescripcion(e.accion());
        registro.setFechaHora(e.fechaHora() != null ? e.fechaHora() : LocalDateTime.now());
        registro.setConsultor(consultor);

        registroAuditoriaDAO.save(registro);
    }
}