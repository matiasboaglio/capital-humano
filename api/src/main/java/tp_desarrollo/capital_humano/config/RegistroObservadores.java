package tp_desarrollo.capital_humano.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tp_desarrollo.capital_humano.patrones.ObservadorAuditoria;
import tp_desarrollo.capital_humano.service.*;

@Component
@RequiredArgsConstructor
public class RegistroObservadores {

    private final GestorPreguntas preguntas;
    private final GestorFunciones funciones;
    private final GestorCompetencias competencias;
    private final GestorFactores factores;
    private final GestorOpciones opciones;
    private final ObservadorAuditoria auditoria;

    @PostConstruct
    public void registrar() {
        preguntas.addObserver(auditoria);
        funciones.addObserver(auditoria);
        competencias.addObserver(auditoria);
        factores.addObserver(auditoria);
        opciones.addObserver(auditoria);
    }
}