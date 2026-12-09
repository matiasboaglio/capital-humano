package tp_desarrollo.capital_humano.config;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import tp_desarrollo.capital_humano.service.GestorCuestionarios;

@Component
@RequiredArgsConstructor
public class CierreProgramado {
    private final GestorCuestionarios cuestionarios;

    @Scheduled(fixedDelay = 60000, initialDelay = 60000)
    public void revisarVencimientos() {
        cuestionarios.actualizarEstados();
    }
}
