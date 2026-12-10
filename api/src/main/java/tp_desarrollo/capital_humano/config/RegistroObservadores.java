package tp_desarrollo.capital_humano.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tp_desarrollo.capital_humano.patrones.*;
import tp_desarrollo.capital_humano.service.*;

@Component
@RequiredArgsConstructor
public class RegistroObservadores {
    private final GestorPreguntas preguntas;
    private final ObservadorAuditoria auditoria;

    @PostConstruct
    public void registrar() {
        preguntas.addObserver(auditoria);
    }
}
