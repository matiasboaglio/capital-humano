package tp_desarrollo.capital_humano.patrones;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Component
@Getter
@Setter
@NoArgsConstructor
public class Exportador {

    private BigDecimal puntajeObtenido;
    private BigDecimal puntajeRequerido;
    private Date fechaCalculo;
    private EstrategiaExportacion estrategia;

    public Exportador(EstrategiaExportacion estrategia) {
        this.estrategia = estrategia;
    }

    public void exportar(List<String> encabezados, List<String[]> filas, String ruta) {
        if (estrategia == null) {
            throw new IllegalStateException("No se ha configurado una estrategia de exportación");
        }
        estrategia.exportar(encabezados, filas, ruta);
    }
}